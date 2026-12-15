package centreformation.controller;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import centreformation.dao.Connexion;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controleur de l'ecran de test : verifie la connexion a la base
 * et affiche le nombre d'etudiants.
 */
public class TestController {

    @FXML
    private Label lblStatut;

    @FXML
    private Label lblNombreEtudiants;

    // Appelee automatiquement par JavaFX apres le chargement du FXML
    @FXML
    public void initialize() {
        try (Connection cn = Connexion.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM etudiant")) {

            rs.next();
            lblStatut.setText("Connexion reussie");
            lblNombreEtudiants.setText("Nombre d'etudiants : " + rs.getInt(1));

        } catch (SQLException e) {
            lblStatut.setText("Echec de connexion");
            lblNombreEtudiants.setText(e.getMessage());
        }
    }
}
