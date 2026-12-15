package centreformation.controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import centreformation.dao.Connexion;
import centreformation.model.Etudiant;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controleur de l'ecran "Etudiants". Le SQL est ecrit directement ici.
 *
 * Lien avec Scene Builder :
 *  - chaque @FXML ci-dessous porte le meme nom que le "fx:id" du composant
 *  - chaque methode @FXML porte le meme nom que le "On Action" du bouton
 */
public class EtudiantController {

    // ---------- Composants dessines dans Scene Builder (fx:id) ----------
    @FXML private TextField txtId;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtCin;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtAdresse;
    @FXML private DatePicker dpNaissance;
    @FXML private TextField txtRecherche;

    @FXML private TableView<Etudiant> table;
    @FXML private TableColumn<Etudiant, Integer> colId;
    @FXML private TableColumn<Etudiant, String> colNom;
    @FXML private TableColumn<Etudiant, String> colPrenom;
    @FXML private TableColumn<Etudiant, String> colCin;
    @FXML private TableColumn<Etudiant, LocalDate> colNaissance;
    @FXML private TableColumn<Etudiant, String> colTelephone;
    @FXML private TableColumn<Etudiant, String> colEmail;
    @FXML private TableColumn<Etudiant, String> colAdresse;

    // ---------- Demarrage de l'ecran ----------

    // JavaFX appelle cette methode automatiquement, une fois l'ecran charge
    @FXML
    public void initialize() {
        // 1. Chaque colonne affiche un attribut de Etudiant ("nom" -> getNom())
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCin.setCellValueFactory(new PropertyValueFactory<>("cin"));
        colNaissance.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));

        // 2. Clic sur une ligne : le formulaire se remplit
        table.getSelectionModel().selectedItemProperty().addListener(
            (observable, ancien, etudiant) -> {
                if (etudiant != null) {
                    remplirFormulaire(etudiant);
                }
            });

        // 3. Recherche en direct : le tableau se met a jour a chaque lettre
        txtRecherche.textProperty().addListener(
            (observable, ancien, nouveau) -> chargerTable());

        chargerTable();
    }

    // ---------- Boutons (On Action dans Scene Builder) ----------

    @FXML
    private void ajouter() {
        if (champsVides()) {
            message("Tous les champs sont obligatoires.");
            return;
        }

        String cin = txtCin.getText().trim().toUpperCase();
        String sql = "INSERT INTO etudiant "
                   + "(nom, prenom, cin, date_naissance, telephone, email, adresse) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            // Regle 1 : le CIN doit etre unique
            if (cinExiste(cin, 0)) {
                message("Ce CIN existe déjà.");
                return;
            }
            try (Connection cn = Connexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                donnerValeurs(ps, cin);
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
        Etudiant selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord un étudiant dans le tableau.");
            return;
        }
        if (champsVides()) {
            message("Tous les champs sont obligatoires.");
            return;
        }

        String cin = txtCin.getText().trim().toUpperCase();
        String sql = "UPDATE etudiant SET nom = ?, prenom = ?, cin = ?, "
                   + "date_naissance = ?, telephone = ?, email = ?, adresse = ? "
                   + "WHERE id_etudiant = ?";
        try {
            if (cinExiste(cin, selection.getId())) {
                message("Ce CIN est déjà utilisé par un autre étudiant.");
                return;
            }
            try (Connection cn = Connexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                donnerValeurs(ps, cin);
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
        Etudiant selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord un étudiant dans le tableau.");
            return;
        }

        Alert confirmation = new Alert(AlertType.CONFIRMATION, "Supprimer cet étudiant ?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM etudiant WHERE id_etudiant = ?";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, selection.getId());
            ps.executeUpdate();

        } catch (SQLException ex) {
            // 1451 = MySQL refuse : l'etudiant a des inscriptions (cle etrangere)
            if (ex.getErrorCode() == 1451) {
                message("Impossible de supprimer : cet étudiant a des inscriptions.");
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
        txtNom.clear();
        txtPrenom.clear();
        txtCin.clear();
        txtTelephone.clear();
        txtEmail.clear();
        txtAdresse.clear();
        dpNaissance.setValue(null);
        table.getSelectionModel().clearSelection();
    }

    // ---------- Methodes utilitaires ----------

    // Lit la table "etudiant" (filtree par la recherche) et remplit le tableau
    private void chargerTable() {
        ObservableList<Etudiant> liste = FXCollections.observableArrayList();
        String sql = "SELECT * FROM etudiant "
                   + "WHERE nom LIKE ? OR prenom LIKE ? OR cin LIKE ? "
                   + "ORDER BY nom, prenom";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String motif = "%" + txtRecherche.getText().trim() + "%";
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);

            try (ResultSet rs = ps.executeQuery()) {
                // Chaque ligne SQL devient un objet Etudiant
                while (rs.next()) {
                    liste.add(new Etudiant(
                        rs.getInt("id_etudiant"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("cin"),
                        rs.getDate("date_naissance").toLocalDate(),
                        rs.getString("telephone"),
                        rs.getString("email"),
                        rs.getString("adresse")));
                }
            }
            table.setItems(liste);

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
        }
    }

    // Place les valeurs du formulaire dans les 7 "?" de INSERT / UPDATE
    private void donnerValeurs(PreparedStatement ps, String cin) throws SQLException {
        ps.setString(1, txtNom.getText().trim());
        ps.setString(2, txtPrenom.getText().trim());
        ps.setString(3, cin);
        ps.setDate(4, Date.valueOf(dpNaissance.getValue()));
        ps.setString(5, txtTelephone.getText().trim());
        ps.setString(6, txtEmail.getText().trim());
        ps.setString(7, txtAdresse.getText().trim());
    }

    // Vrai si un AUTRE etudiant a deja ce CIN (idExclu = 0 pour un nouvel etudiant)
    private boolean cinExiste(String cin, int idExclu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM etudiant WHERE cin = ? AND id_etudiant <> ?";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cin);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Copie un etudiant dans les champs du formulaire
    private void remplirFormulaire(Etudiant e) {
        txtId.setText(String.valueOf(e.getId()));
        txtNom.setText(e.getNom());
        txtPrenom.setText(e.getPrenom());
        txtCin.setText(e.getCin());
        txtTelephone.setText(e.getTelephone());
        txtEmail.setText(e.getEmail());
        txtAdresse.setText(e.getAdresse());
        dpNaissance.setValue(e.getDateNaissance());
    }

    // Regle 12 : vrai si un champ obligatoire est vide
    private boolean champsVides() {
        return txtNom.getText().trim().isEmpty()
            || txtPrenom.getText().trim().isEmpty()
            || txtCin.getText().trim().isEmpty()
            || txtTelephone.getText().trim().isEmpty()
            || txtEmail.getText().trim().isEmpty()
            || txtAdresse.getText().trim().isEmpty()
            || dpNaissance.getValue() == null;
    }

    private void message(String texte) {
        new Alert(AlertType.INFORMATION, texte).showAndWait();
    }
}
