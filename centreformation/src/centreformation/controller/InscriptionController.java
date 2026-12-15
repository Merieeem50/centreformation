package centreformation.controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import centreformation.dao.Connexion;
import centreformation.model.Etudiant;
import centreformation.model.Formation;
import centreformation.model.Inscription;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controleur de l'ecran "Inscriptions".
 * C'est ici que sont verifiees les regles 9 et 10 (voir verifierRegles).
 */
public class InscriptionController {

    // ---------- Composants dessines dans Scene Builder (fx:id) ----------
    @FXML private TextField txtId;
    @FXML private ComboBox<Etudiant> cbEtudiant;
    @FXML private ComboBox<Formation> cbFormation;
    @FXML private DatePicker dpInscription;
    @FXML private DatePicker dpDebut;
    @FXML private ComboBox<String> cbStatut;
    @FXML private TextField txtRecherche;

    @FXML private TableView<Inscription> table;
    @FXML private TableColumn<Inscription, Integer> colId;
    @FXML private TableColumn<Inscription, String> colEtudiant;
    @FXML private TableColumn<Inscription, String> colFormation;
    @FXML private TableColumn<Inscription, LocalDate> colInscription;
    @FXML private TableColumn<Inscription, LocalDate> colDebut;
    @FXML private TableColumn<Inscription, String> colStatut;

    // ---------- Demarrage de l'ecran ----------

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEtudiant.setCellValueFactory(new PropertyValueFactory<>("nomEtudiant"));
        colFormation.setCellValueFactory(new PropertyValueFactory<>("titreFormation"));
        colInscription.setCellValueFactory(new PropertyValueFactory<>("dateInscription"));
        colDebut.setCellValueFactory(new PropertyValueFactory<>("dateDebut"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        // Les trois statuts possibles
        cbStatut.getItems().addAll("En attente", "Confirmée", "Annulée");

        table.getSelectionModel().selectedItemProperty().addListener(
            (observable, ancien, inscription) -> {
                if (inscription != null) {
                    remplirFormulaire(inscription);
                }
            });

        txtRecherche.textProperty().addListener(
            (observable, ancien, nouveau) -> chargerTable());

        chargerListes();
        chargerTable();
        vider(); // valeurs par defaut : date du jour, statut "En attente"
    }

    // ---------- Boutons (On Action dans Scene Builder) ----------

    @FXML
    private void ajouter() {
        if (!formulaireValide()) {
            return;
        }

        String sql = "INSERT INTO inscription "
                   + "(date_inscription, date_debut, statut, id_etudiant, id_formation) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try {
            String erreur = verifierRegles(
                cbEtudiant.getValue().getId(), cbFormation.getValue().getId(),
                cbStatut.getValue(), 0);
            if (erreur != null) {
                message(erreur);
                return;
            }

            try (Connection cn = Connexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                donnerValeurs(ps);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
            return;
        }

        chargerTable();
        vider();
    }

    @FXML
    private void modifier() {
        Inscription selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord une inscription dans le tableau.");
            return;
        }
        if (!formulaireValide()) {
            return;
        }

        String sql = "UPDATE inscription SET date_inscription = ?, date_debut = ?, "
                   + "statut = ?, id_etudiant = ?, id_formation = ? "
                   + "WHERE id_inscription = ?";
        try {
            // On passe l'id de cette inscription pour ne pas la compter elle-meme
            String erreur = verifierRegles(
                cbEtudiant.getValue().getId(), cbFormation.getValue().getId(),
                cbStatut.getValue(), selection.getId());
            if (erreur != null) {
                message(erreur);
                return;
            }

            try (Connection cn = Connexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                donnerValeurs(ps);
                ps.setInt(6, selection.getId());
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
            return;
        }

        chargerTable();
        vider();
    }

    // Annuler = passer le statut a "Annulée" (on ne supprime pas la ligne)
    @FXML
    private void annuler() {
        Inscription selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord une inscription dans le tableau.");
            return;
        }
        if (selection.getStatut().equals("Annulée")) {
            message("Cette inscription est déjà annulée.");
            return;
        }

        Alert confirmation = new Alert(AlertType.CONFIRMATION, "Annuler cette inscription ?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "UPDATE inscription SET statut = 'Annulée' WHERE id_inscription = ?";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, selection.getId());
            ps.executeUpdate();

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
            return;
        }

        chargerTable();
        vider();
    }

    @FXML
    private void vider() {
        txtId.clear();
        cbEtudiant.setValue(null);
        cbFormation.setValue(null);
        dpInscription.setValue(LocalDate.now());
        dpDebut.setValue(null);
        cbStatut.setValue("En attente");
        table.getSelectionModel().clearSelection();
    }

    // ---------- Regles de gestion ----------

    /**
     * Retourne un message d'erreur si une regle est violee, sinon null.
     * idInscription = 0 pour une nouvelle inscription.
     */
    private String verifierRegles(int idEtudiant, int idFormation, String statut,
                                  int idInscription) throws SQLException {

        // Regle 9 : un etudiant ne peut pas avoir deux inscriptions ACTIVES
        // (En attente ou Confirmée) a la meme formation
        if (!statut.equals("Annulée")) {
            int actives = lireNombre(
                "SELECT COUNT(*) FROM inscription "
                + "WHERE id_etudiant = ? AND id_formation = ? "
                + "AND statut <> 'Annulée' AND id_inscription <> ?",
                idEtudiant, idFormation, idInscription);

            if (actives > 0) {
                return "Cet étudiant a déjà une inscription active à cette formation.";
            }
        }

        // Regle 10 : les inscriptions confirmees ne depassent pas la capacite
        if (statut.equals("Confirmée")) {
            int confirmees = lireNombre(
                "SELECT COUNT(*) FROM inscription "
                + "WHERE id_formation = ? AND statut = 'Confirmée' AND id_inscription <> ?",
                idFormation, idInscription);
            int capacite = lireNombre(
                "SELECT capacite_max FROM formation WHERE id_formation = ?",
                idFormation);

            if (confirmees >= capacite) {
                return "La capacité maximale de cette formation est atteinte ("
                       + capacite + " places).";
            }
        }
        return null;
    }

    // Execute une requete qui renvoie un seul nombre.
    // Les valeurs remplacent les "?" dans l'ordre.
    private int lireNombre(String sql, int... valeurs) throws SQLException {
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            for (int i = 0; i < valeurs.length; i++) {
                ps.setInt(i + 1, valeurs[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ---------- Methodes utilitaires ----------

    // Remplit les deux listes deroulantes (etudiants et formations)
    private void chargerListes() {
        ObservableList<Etudiant> etudiants = FXCollections.observableArrayList();
        ObservableList<Formation> formations = FXCollections.observableArrayList();

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps1 = cn.prepareStatement("SELECT * FROM etudiant ORDER BY nom, prenom");
             ResultSet rs1 = ps1.executeQuery();
             PreparedStatement ps2 = cn.prepareStatement("SELECT * FROM formation ORDER BY intitule");
             ResultSet rs2 = ps2.executeQuery()) {

            while (rs1.next()) {
                etudiants.add(new Etudiant(
                    rs1.getInt("id_etudiant"), rs1.getString("nom"),
                    rs1.getString("prenom"), rs1.getString("cin")));
            }
            while (rs2.next()) {
                formations.add(new Formation(
                    rs2.getInt("id_formation"), rs2.getString("intitule")));
            }
            cbEtudiant.setItems(etudiants);
            cbFormation.setItems(formations);

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
        }
    }

    // Lit les inscriptions avec le nom de l'etudiant et le titre de la formation
    private void chargerTable() {
        ObservableList<Inscription> liste = FXCollections.observableArrayList();
        String sql = "SELECT i.*, CONCAT(e.prenom, ' ', e.nom) AS nom_etudiant, "
                   + "f.intitule AS titre_formation "
                   + "FROM inscription i "
                   + "JOIN etudiant e ON i.id_etudiant = e.id_etudiant "
                   + "JOIN formation f ON i.id_formation = f.id_formation "
                   + "WHERE e.nom LIKE ? OR e.prenom LIKE ? OR f.intitule LIKE ? OR i.statut LIKE ? "
                   + "ORDER BY i.date_inscription DESC, i.id_inscription DESC";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String motif = "%" + txtRecherche.getText().trim() + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, motif);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Inscription(
                        rs.getInt("id_inscription"),
                        rs.getDate("date_inscription").toLocalDate(),
                        rs.getDate("date_debut").toLocalDate(),
                        rs.getString("statut"),
                        rs.getInt("id_etudiant"),
                        rs.getInt("id_formation"),
                        rs.getString("nom_etudiant"),
                        rs.getString("titre_formation")));
                }
            }
            table.setItems(liste);

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
        }
    }

    // Place les valeurs du formulaire dans les 5 "?" de INSERT / UPDATE
    private void donnerValeurs(PreparedStatement ps) throws SQLException {
        ps.setDate(1, Date.valueOf(dpInscription.getValue()));
        ps.setDate(2, Date.valueOf(dpDebut.getValue()));
        ps.setString(3, cbStatut.getValue());
        ps.setInt(4, cbEtudiant.getValue().getId());
        ps.setInt(5, cbFormation.getValue().getId());
    }

    private void remplirFormulaire(Inscription i) {
        txtId.setText(String.valueOf(i.getId()));
        dpInscription.setValue(i.getDateInscription());
        dpDebut.setValue(i.getDateDebut());
        cbStatut.setValue(i.getStatut());

        // Selectionner dans les listes deroulantes l'etudiant et la formation
        for (Etudiant e : cbEtudiant.getItems()) {
            if (e.getId() == i.getIdEtudiant()) {
                cbEtudiant.setValue(e);
                break;
            }
        }
        for (Formation f : cbFormation.getItems()) {
            if (f.getId() == i.getIdFormation()) {
                cbFormation.setValue(f);
                break;
            }
        }
    }

    // Regle 12 : champs obligatoires, et la date de debut suit la date d'inscription
    private boolean formulaireValide() {
        if (cbEtudiant.getValue() == null || cbFormation.getValue() == null
                || dpInscription.getValue() == null || dpDebut.getValue() == null
                || cbStatut.getValue() == null) {
            message("Tous les champs sont obligatoires.");
            return false;
        }
        if (dpDebut.getValue().isBefore(dpInscription.getValue())) {
            message("La date de début ne peut pas être avant la date d'inscription.");
            return false;
        }
        return true;
    }

    private void message(String texte) {
        new Alert(AlertType.INFORMATION, texte).showAndWait();
    }
}
