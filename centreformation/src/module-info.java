module centreformation {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // Main (package application) doit etre accessible a JavaFX
    exports application;

    // FXMLLoader cree les controleurs par reflexion : le package doit etre ouvert
    opens centreformation.controller to javafx.fxml;

    // La TableView lit les getters des classes modele par reflexion
    opens centreformation.model to javafx.base;
}