package centreformation.controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controleur de l'ecran de connexion.
 * Il n'y a qu'un seul administrateur : ses identifiants sont des
 * constantes, il n'y a donc pas de table "utilisateur" en base.
 */
public class LoginController {

    // Identifiants de l'administrateur (a modifier si besoin)
    private static final String LOGIN = "admin";
    private static final String MOT_DE_PASSE = "admin123";

    @FXML
    private TextField txtLogin;

    @FXML
    private PasswordField txtMotDePasse;

    @FXML
    private Label lblErreur;

    // Appelee par le bouton "Se connecter" et par la touche Entree
    @FXML
    private void seConnecter() {
        String login = txtLogin.getText().trim();
        String motDePasse = txtMotDePasse.getText();

        // 1. Champs obligatoires
        if (login.isEmpty() || motDePasse.isEmpty()) {
            lblErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        // 2. Verification des identifiants
        if (login.equals(LOGIN) && motDePasse.equals(MOT_DE_PASSE)) {
            ouvrirApplication();
        } else {
            lblErreur.setText("Identifiants incorrects.");
            txtMotDePasse.clear();
        }
    }

    // Remplace l'ecran de connexion par la fenetre principale
    private void ouvrirApplication() {
        try {
            Parent racine = FXMLLoader.load(
                getClass().getResource("/centreformation/view/MainView.fxml"));

            // Une nouvelle scene n'herite pas du CSS : on le rajoute
            Scene scene = new Scene(racine, 1100, 650);
            scene.getStylesheets().add(
                getClass().getResource("/centreformation/css/style.css").toExternalForm());

            Stage stage = (Stage) txtLogin.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            // La trace complete s'affiche dans la console Eclipse
            e.printStackTrace();

            // A l'ecran : la vraie cause (la derniere de la chaine)
            Throwable cause = e;
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            lblErreur.setText("Erreur : " + cause);
        }
    }
}