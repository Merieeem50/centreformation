package centreformation.controller;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import javafx.scene.layout.StackPane;

/**
 * Controleur de la fenetre principale.
 * Il charge dans la zone centrale l'ecran correspondant au bouton clique.
 */
public class MainController {

    private static final String CHEMIN_VUES = "/centreformation/view/";
    private static final String CHEMIN_CSS = "/centreformation/css/style.css";
    private static final String STYLE_ACTIF = "menu-btn-actif";

    @FXML
    private StackPane zoneContenu;

    @FXML
    private Button btnDashboard;

    @FXML
    private Button btnEtudiants;

    @FXML
    private Button btnFormateurs;

    @FXML
    private Button btnFormations;

    @FXML
    private Button btnInscriptions;

    // Bouton du menu actuellement selectionne
    private Button boutonActif;

    // Appelee automatiquement : on ouvre le tableau de bord au demarrage
    @FXML
    public void initialize() {
        afficherDashboard();
    }

    // ---------- Actions du menu ----------

    @FXML
    private void afficherDashboard() {
        afficher("DashboardView.fxml", btnDashboard);
    }

    @FXML
    private void afficherEtudiants() {
        afficher("EtudiantView.fxml", btnEtudiants);
    }

    @FXML
    private void afficherFormateurs() {
        afficher("FormateurView.fxml", btnFormateurs);
    }

    @FXML
    private void afficherFormations() {
        afficher("FormationView.fxml", btnFormations);
    }

    @FXML
    private void afficherInscriptions() {
        afficher("InscriptionView.fxml", btnInscriptions);
    }

    @FXML
    private void deconnecter() {
        try {
            Parent racine = FXMLLoader.load(
                getClass().getResource(CHEMIN_VUES + "LoginView.fxml"));

            Scene scene = new Scene(racine, 480, 480);
            scene.getStylesheets().add(
                getClass().getResource(CHEMIN_CSS).toExternalForm());

            Stage stage = (Stage) zoneContenu.getScene().getWindow();
            stage.setMaximized(false);
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- Methodes utilitaires ----------

    /**
     * Charge un fichier FXML dans la zone centrale et met en evidence
     * le bouton du menu correspondant.
     */
    private void afficher(String fichier, Button bouton) {
        activer(bouton);

        URL url = getClass().getResource(CHEMIN_VUES + fichier);
        if (url == null) {
            // L'ecran n'existe pas encore : on affiche un message
            zoneContenu.getChildren().setAll(
                creerMessage("Ecran en construction : " + fichier));
            return;
        }

        try {
            Parent vue = FXMLLoader.load(url);
            zoneContenu.getChildren().setAll(vue);
        } catch (IOException e) {
            e.printStackTrace();
            zoneContenu.getChildren().setAll(
                creerMessage("Erreur de chargement : " + fichier));
        }
    }

    // Deplace la mise en evidence vers le bouton clique
    private void activer(Button bouton) {
        if (boutonActif != null) {
            boutonActif.getStyleClass().remove(STYLE_ACTIF);
        }
        bouton.getStyleClass().add(STYLE_ACTIF);
        boutonActif = bouton;
    }

    // Petit label gris affiche quand un ecran n'est pas disponible
    private Node creerMessage(String texte) {
        Label message = new Label(texte);
        message.getStyleClass().add("message-vide");
        return message;
    }
}
