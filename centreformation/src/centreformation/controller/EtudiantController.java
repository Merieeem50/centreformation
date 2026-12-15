package centreformation.controller;

import java.sql.SQLException;
import java.time.LocalDate;

import centreformation.dao.EtudiantDAO;
import centreformation.model.Etudiant;
import javafx.collections.FXCollections;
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
 * Controleur de l'ecran "Etudiants".
 * Il lit le formulaire, verifie les donnees, puis demande au DAO
 * d'agir sur la base. Il ne contient aucun SQL.
 */
public class EtudiantController {

    // ---------- Elements de l'interface (relies par fx:id) ----------
    @FXML
    private TextField txtNom;
    @FXML
    private TextField txtPrenom;
    @FXML
    private TextField txtCin;
    @FXML
    private DatePicker dpNaissance;
    @FXML
    private TextField txtTelephone;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtAdresse;
    @FXML
    private TextField txtRecherche;

    @FXML
    private TableView<Etudiant> tableEtudiants;
    @FXML
    private TableColumn<Etudiant, Integer> colId;
    @FXML
    private TableColumn<Etudiant, String> colNom;
    @FXML
    private TableColumn<Etudiant, String> colPrenom;
    @FXML
    private TableColumn<Etudiant, String> colCin;
    @FXML
    private TableColumn<Etudiant, LocalDate> colNaissance;
    @FXML
    private TableColumn<Etudiant, String> colTelephone;
    @FXML
    private TableColumn<Etudiant, String> colEmail;
    @FXML
    private TableColumn<Etudiant, String> colAdresse;

    private final EtudiantDAO dao = new EtudiantDAO();

    // ---------- Initialisation ----------

    // Appelee automatiquement apres le chargement du FXML
    @FXML
    public void initialize() {
        // Chaque colonne affiche l'attribut de Etudiant du meme nom
        // (ex : "nom" -> getNom())
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colCin.setCellValueFactory(new PropertyValueFactory<>("cin"));
        colNaissance.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));

        // Clic sur une ligne : le formulaire se remplit
        tableEtudiants.getSelectionModel().selectedItemProperty().addListener(
            (observable, ancien, selection) -> {
                if (selection != null) {
                    remplirFormulaire(selection);
                }
            });

        // Recherche en direct : le tableau se met a jour a chaque lettre tapee
        txtRecherche.textProperty().addListener(
            (observable, ancien, nouveau) -> chargerTable());

        chargerTable();
    }

    // ---------- Actions des boutons ----------

    @FXML
    private void ajouter() {
        Etudiant etudiant = lireFormulaire(0);
        if (etudiant == null) {
            return; // donnees invalides : le message a deja ete affiche
        }

        try {
            if (dao.existeCin(etudiant.getCin(), 0)) {
                afficherAlerte(AlertType.ERROR, "Ce CIN existe déjà.");
                return;
            }
            dao.ajouter(etudiant);
            chargerTable();
            viderFormulaire();
            afficherAlerte(AlertType.INFORMATION, "Étudiant ajouté avec succès.");
        } catch (SQLException ex) {
            afficherErreurBase(ex);
        }
    }

    @FXML
    private void modifier() {
        Etudiant selection = tableEtudiants.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherAlerte(AlertType.WARNING, "Sélectionnez d'abord un étudiant dans le tableau.");
            return;
        }

        Etudiant etudiant = lireFormulaire(selection.getId());
        if (etudiant == null) {
            return;
        }

        try {
            if (dao.existeCin(etudiant.getCin(), etudiant.getId())) {
                afficherAlerte(AlertType.ERROR, "Ce CIN est déjà utilisé par un autre étudiant.");
                return;
            }
            dao.modifier(etudiant);
            chargerTable();
            viderFormulaire();
            afficherAlerte(AlertType.INFORMATION, "Étudiant modifié avec succès.");
        } catch (SQLException ex) {
            afficherErreurBase(ex);
        }
    }

    @FXML
    private void supprimer() {
        Etudiant selection = tableEtudiants.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherAlerte(AlertType.WARNING, "Sélectionnez d'abord un étudiant dans le tableau.");
            return;
        }

        // Demande de confirmation
        Alert confirmation = new Alert(AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Supprimer l'étudiant "
            + selection.getPrenom() + " " + selection.getNom() + " ?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            dao.supprimer(selection.getId());
            chargerTable();
            viderFormulaire();
        } catch (SQLException ex) {
            // 1451 = erreur MySQL "cle etrangere" (l'etudiant a des inscriptions)
            if (ex.getErrorCode() == 1451) {
                afficherAlerte(AlertType.ERROR,
                    "Impossible de supprimer : cet étudiant a des inscriptions.");
            } else {
                afficherErreurBase(ex);
            }
        }
    }

    @FXML
    private void viderFormulaire() {
        txtNom.clear();
        txtPrenom.clear();
        txtCin.clear();
        dpNaissance.setValue(null);
        txtTelephone.clear();
        txtEmail.clear();
        txtAdresse.clear();
        tableEtudiants.getSelectionModel().clearSelection();
    }

    // ---------- Methodes utilitaires ----------

    // Recharge le tableau selon le texte de recherche
    private void chargerTable() {
        try {
            String motCle = txtRecherche.getText().trim();
            tableEtudiants.setItems(
                FXCollections.observableArrayList(dao.rechercher(motCle)));
        } catch (SQLException ex) {
            afficherErreurBase(ex);
        }
    }

    // Copie un etudiant dans les champs du formulaire
    private void remplirFormulaire(Etudiant e) {
        txtNom.setText(e.getNom());
        txtPrenom.setText(e.getPrenom());
        txtCin.setText(e.getCin());
        dpNaissance.setValue(e.getDateNaissance());
        txtTelephone.setText(e.getTelephone());
        txtEmail.setText(e.getEmail());
        txtAdresse.setText(e.getAdresse());
    }

    /**
     * Lit le formulaire et verifie les donnees.
     * Retourne l'etudiant, ou null si une donnee est invalide
     * (dans ce cas, un message d'erreur est affiche).
     */
    private Etudiant lireFormulaire(int id) {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String cin = txtCin.getText().trim().toUpperCase();
        LocalDate naissance = dpNaissance.getValue();
        String telephone = txtTelephone.getText().trim();
        String email = txtEmail.getText().trim();
        String adresse = txtAdresse.getText().trim();

        // Regle 12 : champs obligatoires
        if (nom.isEmpty() || prenom.isEmpty() || cin.isEmpty() || naissance == null
                || telephone.isEmpty() || email.isEmpty() || adresse.isEmpty()) {
            afficherAlerte(AlertType.WARNING, "Tous les champs sont obligatoires.");
            return null;
        }
        // CIN marocain : 1 ou 2 lettres suivies de 5 ou 6 chiffres
        if (!cin.matches("[A-Z]{1,2}[0-9]{5,6}")) {
            afficherAlerte(AlertType.WARNING, "CIN invalide (exemple : AB123456).");
            return null;
        }
        if (!naissance.isBefore(LocalDate.now())) {
            afficherAlerte(AlertType.WARNING, "La date de naissance doit être dans le passé.");
            return null;
        }
        if (!telephone.matches("[0-9+ ]{8,15}")) {
            afficherAlerte(AlertType.WARNING, "Numéro de téléphone invalide.");
            return null;
        }
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            afficherAlerte(AlertType.WARNING, "Adresse e-mail invalide.");
            return null;
        }

        return new Etudiant(id, nom, prenom, cin, naissance, telephone, email, adresse);
    }

    private void afficherAlerte(AlertType type, String message) {
        Alert alerte = new Alert(type);
        alerte.setTitle("Étudiants");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }

    private void afficherErreurBase(SQLException ex) {
        ex.printStackTrace();
        afficherAlerte(AlertType.ERROR, "Erreur de base de données : " + ex.getMessage());
    }
}
