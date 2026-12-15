package centreformation.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import centreformation.dao.Connexion;
import centreformation.model.Formateur;
import centreformation.model.Formation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controleur de l'ecran "Formations". Meme structure que EtudiantController,
 * avec en plus une liste deroulante pour choisir le formateur responsable.
 */
public class FormationController {

    // ---------- Composants dessines dans Scene Builder (fx:id) ----------
    @FXML private TextField txtId;
    @FXML private TextField txtIntitule;
    @FXML private TextField txtDomaine;
    @FXML private ComboBox<Formateur> cbFormateur;
    @FXML private TextField txtDuree;
    @FXML private TextField txtPrix;
    @FXML private TextField txtCapacite;
    @FXML private TextField txtDescription;
    @FXML private TextField txtRecherche;

    @FXML private TableView<Formation> table;
    @FXML private TableColumn<Formation, Integer> colId;
    @FXML private TableColumn<Formation, String> colIntitule;
    @FXML private TableColumn<Formation, String> colDomaine;
    @FXML private TableColumn<Formation, Integer> colDuree;
    @FXML private TableColumn<Formation, Double> colPrix;
    @FXML private TableColumn<Formation, Integer> colCapacite;
    @FXML private TableColumn<Formation, String> colFormateur;

    // ---------- Demarrage de l'ecran ----------

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colIntitule.setCellValueFactory(new PropertyValueFactory<>("intitule"));
        colDomaine.setCellValueFactory(new PropertyValueFactory<>("domaine"));
        colDuree.setCellValueFactory(new PropertyValueFactory<>("dureeHeures"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colCapacite.setCellValueFactory(new PropertyValueFactory<>("capaciteMax"));
        colFormateur.setCellValueFactory(new PropertyValueFactory<>("nomFormateur"));

        table.getSelectionModel().selectedItemProperty().addListener(
            (observable, ancien, formation) -> {
                if (formation != null) {
                    remplirFormulaire(formation);
                }
            });

        txtRecherche.textProperty().addListener(
            (observable, ancien, nouveau) -> chargerTable());

        chargerFormateurs();
        chargerTable();
    }

    // ---------- Boutons (On Action dans Scene Builder) ----------

    @FXML
    private void ajouter() {
        if (!formulaireValide()) {
            return;
        }

        String sql = "INSERT INTO formation "
                   + "(intitule, description, domaine, duree_heures, prix, capacite_max, id_formateur) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            donnerValeurs(ps);
            ps.executeUpdate();

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
            return;
        }

        chargerTable();
        vider();
    }

    @FXML
    private void modifier() {
        Formation selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord une formation dans le tableau.");
            return;
        }
        if (!formulaireValide()) {
            return;
        }

        String sql = "UPDATE formation SET intitule = ?, description = ?, domaine = ?, "
                   + "duree_heures = ?, prix = ?, capacite_max = ?, id_formateur = ? "
                   + "WHERE id_formation = ?";
        try {
            // Regle 10 : la nouvelle capacite ne peut pas etre inferieure
            // au nombre d'inscriptions deja confirmees
            int confirmees = compterConfirmees(selection.getId());
            int capacite = Integer.parseInt(txtCapacite.getText().trim());
            if (capacite < confirmees) {
                message("La capacité ne peut pas être inférieure au nombre d'inscriptions confirmées ("
                        + confirmees + ").");
                return;
            }

            try (Connection cn = Connexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                donnerValeurs(ps);
                ps.setInt(8, selection.getId());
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
    private void supprimer() {
        Formation selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord une formation dans le tableau.");
            return;
        }

        Alert confirmation = new Alert(AlertType.CONFIRMATION, "Supprimer cette formation ?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM formation WHERE id_formation = ?";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, selection.getId());
            ps.executeUpdate();

        } catch (SQLException ex) {
            // 1451 = MySQL refuse : la formation a des inscriptions (cle etrangere)
            if (ex.getErrorCode() == 1451) {
                message("Impossible de supprimer : cette formation a des inscriptions.");
            } else {
                message("Erreur de base de données : " + ex.getMessage());
            }
            return;
        }

        chargerTable();
        vider();
    }

    @FXML
    private void vider() {
        txtId.clear();
        txtIntitule.clear();
        txtDomaine.clear();
        cbFormateur.setValue(null);
        txtDuree.clear();
        txtPrix.clear();
        txtCapacite.clear();
        txtDescription.clear();
        table.getSelectionModel().clearSelection();
    }

    // ---------- Methodes utilitaires ----------

    // Remplit la liste deroulante avec tous les formateurs
    private void chargerFormateurs() {
        ObservableList<Formateur> liste = FXCollections.observableArrayList();
        String sql = "SELECT * FROM formateur ORDER BY nom, prenom";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new Formateur(
                    rs.getInt("id_formateur"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("specialite"),
                    rs.getString("telephone"),
                    rs.getString("email")));
            }
            cbFormateur.setItems(liste);

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
        }
    }

    // Lit la table "formation" avec le nom du formateur (jointure)
    private void chargerTable() {
        ObservableList<Formation> liste = FXCollections.observableArrayList();
        String sql = "SELECT f.*, CONCAT(fo.prenom, ' ', fo.nom) AS nom_formateur "
                   + "FROM formation f "
                   + "JOIN formateur fo ON f.id_formateur = fo.id_formateur "
                   + "WHERE f.intitule LIKE ? OR f.domaine LIKE ? "
                   + "ORDER BY f.intitule";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String motif = "%" + txtRecherche.getText().trim() + "%";
            ps.setString(1, motif);
            ps.setString(2, motif);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Formation(
                        rs.getInt("id_formation"),
                        rs.getString("intitule"),
                        rs.getString("description"),
                        rs.getString("domaine"),
                        rs.getInt("duree_heures"),
                        rs.getDouble("prix"),
                        rs.getInt("capacite_max"),
                        rs.getInt("id_formateur"),
                        rs.getString("nom_formateur")));
                }
            }
            table.setItems(liste);

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
        }
    }

    // Nombre d'inscriptions confirmees d'une formation
    private int compterConfirmees(int idFormation) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscription "
                   + "WHERE id_formation = ? AND statut = 'Confirmée'";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idFormation);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Place les valeurs du formulaire dans les 7 "?" de INSERT / UPDATE
    // (le formulaire a deja ete verifie par formulaireValide)
    private void donnerValeurs(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtIntitule.getText().trim());
        ps.setString(2, txtDescription.getText().trim());
        ps.setString(3, txtDomaine.getText().trim());
        ps.setInt(4, Integer.parseInt(txtDuree.getText().trim()));
        ps.setDouble(5, Double.parseDouble(txtPrix.getText().trim().replace(',', '.')));
        ps.setInt(6, Integer.parseInt(txtCapacite.getText().trim()));
        ps.setInt(7, cbFormateur.getValue().getId());
    }

    private void remplirFormulaire(Formation f) {
        txtId.setText(String.valueOf(f.getId()));
        txtIntitule.setText(f.getIntitule());
        txtDomaine.setText(f.getDomaine());
        txtDuree.setText(String.valueOf(f.getDureeHeures()));
        txtPrix.setText(String.valueOf(f.getPrix()));
        txtCapacite.setText(String.valueOf(f.getCapaciteMax()));
        txtDescription.setText(f.getDescription());

        // Selectionner dans la liste deroulante le formateur de cette formation
        for (Formateur formateur : cbFormateur.getItems()) {
            if (formateur.getId() == f.getIdFormateur()) {
                cbFormateur.setValue(formateur);
                break;
            }
        }
    }

    // Regles 11 et 12 : champs obligatoires, nombres strictement positifs
    private boolean formulaireValide() {
        if (txtIntitule.getText().trim().isEmpty()
                || txtDomaine.getText().trim().isEmpty()
                || txtDuree.getText().trim().isEmpty()
                || txtPrix.getText().trim().isEmpty()
                || txtCapacite.getText().trim().isEmpty()
                || cbFormateur.getValue() == null) {
            message("Tous les champs sont obligatoires (sauf la description).");
            return false;
        }

        try {
            int duree = Integer.parseInt(txtDuree.getText().trim());
            double prix = Double.parseDouble(txtPrix.getText().trim().replace(',', '.'));
            int capacite = Integer.parseInt(txtCapacite.getText().trim());

            if (duree <= 0 || prix <= 0 || capacite <= 0) {
                message("La durée, le prix et la capacité doivent être strictement positifs.");
                return false;
            }
        } catch (NumberFormatException ex) {
            message("La durée, le prix et la capacité doivent être des nombres.");
            return false;
        }
        return true;
    }

    private void message(String texte) {
        new Alert(AlertType.INFORMATION, texte).showAndWait();
    }
}
