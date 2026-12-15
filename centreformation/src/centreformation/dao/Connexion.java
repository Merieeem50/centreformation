package centreformation.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe unique chargee d'ouvrir la connexion a la base MySQL (XAMPP).
 * Tous les DAO appelleront Connexion.getConnection().
 */
public class Connexion {

    // Parametres par defaut de XAMPP : utilisateur "root", mot de passe vide
    private static final String URL =
        "jdbc:mysql://localhost:3306/centre_formation"
        + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";
    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = "";

    // Constructeur prive : la classe ne s'instancie pas
    private Connexion() {
    }

    /**
     * Ouvre une nouvelle connexion. Le code appelant doit la fermer,
     * le plus simple est un try-with-resources :
     *
     *   try (Connection cn = Connexion.getConnection()) { ... }
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
