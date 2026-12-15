package centreformation.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import centreformation.dao.Connexion;
import centreformation.model.Inscription;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controleur du tableau de bord : il ne fait que LIRE la base
 * (comptages, statistiques, dernieres inscriptions).
 */
public class DashboardController {

    // ---------- Composants dessines dans Scene Builder (fx:id) ----------
    @FXML private Label lblEtudiants;
    @FXML private Label lblFormateurs;
    @FXML private Label lblFormations;
    @FXML private Label lblInscriptions;

    @FXML private PieChart chartStatuts;
    @FXML private BarChart<String, Number> chartFormations;

    @FXML private TableView<Inscription> tableDernieres;
    @FXML private TableColumn<Inscription, String> colEtudiant;
    @FXML private TableColumn<Inscription, String> colFormation;
    @FXML private TableColumn<Inscription, LocalDate> colDate;
    @FXML private TableColumn<Inscription, String> colStatut;

    // ---------- Demarrage de l'ecran ----------

    @FXML
    public void initialize() {
        colEtudiant.setCellValueFactory(new PropertyValueFactory<>("nomEtudiant"));
        colFormation.setCellValueFactory(new PropertyValueFactory<>("titreFormation"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateInscription"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        try {
            // 1. Les 4 totaux
            lblEtudiants.setText(String.valueOf(compter("etudiant")));
            lblFormateurs.setText(String.valueOf(compter("formateur")));
            lblFormations.setText(String.valueOf(compter("formation")));
            lblInscriptions.setText(String.valueOf(compter("inscription")));

            // 2. Les statistiques et le tableau
            chargerGraphiqueStatuts();
            chargerGraphiqueFormations();
            chargerDernieresInscriptions();

        } catch (SQLException ex) {
            new Alert(AlertType.ERROR,
                "Erreur de base de données : " + ex.getMessage()).showAndWait();
        }
    }

    // ---------- Methodes utilitaires ----------

    // Nombre de lignes d'une table (le nom de la table vient de ce fichier)
    private int compter(String table) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    // Camembert : nombre d'inscriptions pour chaque statut
    private void chargerGraphiqueStatuts() throws SQLException {
        ObservableList<PieChart.Data> donnees = FXCollections.observableArrayList();
        String sql = "SELECT statut, COUNT(*) AS total FROM inscription GROUP BY statut";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int total = rs.getInt("total");
                donnees.add(new PieChart.Data(rs.getString("statut") + " (" + total + ")", total));
            }
        }
        chartStatuts.setData(donnees);
    }

    // Histogramme : inscriptions actives (non annulees) par formation
    private void chargerGraphiqueFormations() throws SQLException {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        String sql = "SELECT f.intitule, COUNT(i.id_inscription) AS total "
                   + "FROM formation f "
                   + "LEFT JOIN inscription i ON i.id_formation = f.id_formation "
                   + "AND i.statut <> 'Annulée' "
                   + "GROUP BY f.id_formation, f.intitule";
        int maximum = 0;

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int total = rs.getInt("total");
                serie.getData().add(new XYChart.Data<>(rs.getString("intitule"), total));
                maximum = Math.max(maximum, total);
            }
        }
        chartFormations.getData().add(serie);
        chartFormations.setLegendVisible(false);

        // Axe vertical : graduations entieres (0, 1, 2...)
        NumberAxis axeY = (NumberAxis) chartFormations.getYAxis();
        axeY.setAutoRanging(false);
        axeY.setLowerBound(0);
        axeY.setUpperBound(maximum + 1);
        axeY.setTickUnit(1);
        axeY.setMinorTickVisible(false);
    }

    // Les 5 inscriptions les plus recentes
    private void chargerDernieresInscriptions() throws SQLException {
        ObservableList<Inscription> liste = FXCollections.observableArrayList();
        String sql = "SELECT i.*, CONCAT(e.prenom, ' ', e.nom) AS nom_etudiant, "
                   + "f.intitule AS titre_formation "
                   + "FROM inscription i "
                   + "JOIN etudiant e ON i.id_etudiant = e.id_etudiant "
                   + "JOIN formation f ON i.id_formation = f.id_formation "
                   + "ORDER BY i.date_inscription DESC, i.id_inscription DESC "
                   + "LIMIT 5";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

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
        tableDernieres.setItems(liste);
    }
}
