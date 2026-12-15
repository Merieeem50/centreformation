package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entree de l'application : affiche l'ecran de connexion.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent racine = FXMLLoader.load(
            getClass().getResource("/centreformation/view/LoginView.fxml"));

        Scene scene = new Scene(racine, 480, 480);
        scene.getStylesheets().add(
            getClass().getResource("/centreformation/css/style.css").toExternalForm());

        stage.setTitle("Gestion d'un centre de formation");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}