package centreformation.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import centreformation.dao.Connexion;
import centreformation.model.Formateur;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controleur de l'ecran "Formateurs". Meme structure que EtudiantController.
 */
public class FormateurController {

    // ---------- Composants dessines dans Scene Builder (fx:id) ----------
    @FXML private TextField txtId;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtSpecialite;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtRecherche;

    @FXML private TableView<Formateur> table;
    @FXML private TableColumn<Formateur, Integer> colId;
    @FXML private TableColumn<Formateur, String> colNom;
    @FXML private TableColumn<Formateur, String> colPrenom;
    @FXML private TableColumn<Formateur, String> colSpecialite;
    @FXML private TableColumn<Formateur, String> colTelephone;
    @FXML private TableColumn<Formateur, String> colEmail;

    // ---------- Demarrage de l'ecran ----------

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colSpecialite.setCellValueFactory(new PropertyValueFactory<>("specialite"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Clic sur une ligne : le formulaire se remplit
        table.getSelectionModel().selectedItemProperty().addListener(
            (observable, ancien, formateur) -> {
                if (formateur != null) {
                    remplirFormulaire(formateur);
                }
            });

        // Recherche en direct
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

        String sql = "INSERT INTO formateur (nom, prenom, specialite, telephone, email) "
                   + "VALUES (?, ?, ?, ?, ?)";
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
        Formateur selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord un formateur dans le tableau.");
            return;
        }
        if (champsVides()) {
            message("Tous les champs sont obligatoires.");
            return;
        }

        String sql = "UPDATE formateur SET nom = ?, prenom = ?, specialite = ?, "
                   + "telephone = ?, email = ? WHERE id_formateur = ?";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            donnerValeurs(ps);
            ps.setInt(6, selection.getId());
            ps.executeUpdate();

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
            return;
        }

        chargerTable();
        vider();
    }

    @FXML
    private void supprimer() {
        Formateur selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            message("Sélectionnez d'abord un formateur dans le tableau.");
            return;
        }

        Alert confirmation = new Alert(AlertType.CONFIRMATION, "Supprimer ce formateur ?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM formateur WHERE id_formateur = ?";
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, selection.getId());
            ps.executeUpdate();

        } catch (SQLException ex) {
            // 1451 = MySQL refuse : le formateur a des formations (cle etrangere)
            if (ex.getErrorCode() == 1451) {
                message("Impossible de supprimer : ce formateur est responsable de formations.");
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
        txtSpecialite.clear();
        txtTelephone.clear();
        txtEmail.clear();
        table.getSelectionModel().clearSelection();
    }

    // ---------- Methodes utilitaires ----------

    // Lit la table "formateur" (filtree par la recherche) et remplit le tableau
    private void chargerTable() {
        ObservableList<Formateur> liste = FXCollections.observableArrayList();
        String sql = "SELECT * FROM formateur "
                   + "WHERE nom LIKE ? OR prenom LIKE ? OR specialite LIKE ? "
                   + "ORDER BY nom, prenom";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String motif = "%" + txtRecherche.getText().trim() + "%";
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Formateur(
                        rs.getInt("id_formateur"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("specialite"),
                        rs.getString("telephone"),
                        rs.getString("email")));
                }
            }
            table.setItems(liste);

        } catch (SQLException ex) {
            message("Erreur de base de données : " + ex.getMessage());
        }
    }

    // Place les valeurs du formulaire dans les 5 "?" de INSERT / UPDATE
    private void donnerValeurs(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtNom.getText().trim());
        ps.setString(2, txtPrenom.getText().trim());
        ps.setString(3, txtSpecialite.getText().trim());
        ps.setString(4, txtTelephone.getText().trim());
        ps.setString(5, txtEmail.getText().trim());
    }

    private void remplirFormulaire(Formateur f) {
        txtId.setText(String.valueOf(f.getId()));
        txtNom.setText(f.getNom());
        txtPrenom.setText(f.getPrenom());
        txtSpecialite.setText(f.getSpecialite());
        txtTelephone.setText(f.getTelephone());
        txtEmail.setText(f.getEmail());
    }

    // Regle 12 : vrai si un champ obligatoire est vide
    private boolean champsVides() {
        return txtNom.getText().trim().isEmpty()
            || txtPrenom.getText().trim().isEmpty()
            || txtSpecialite.getText().trim().isEmpty()
            || txtTelephone.getText().trim().isEmpty()
            || txtEmail.getText().trim().isEmpty();
    }

    private void message(String texte) {
        new Alert(AlertType.INFORMATION, texte).showAndWait();
    }
}
