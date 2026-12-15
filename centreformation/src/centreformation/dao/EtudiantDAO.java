package centreformation.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import centreformation.model.Etudiant;

/**
 * DAO (Data Access Object) : la seule classe qui contient du SQL
 * pour la table "etudiant". Les controleurs n'ecrivent jamais de SQL.
 */
public class EtudiantDAO {

    // Afficher tous les etudiants
    public List<Etudiant> getAll() throws SQLException {
        return rechercher("");
    }

    // Rechercher par nom, prenom ou CIN (mot vide = tous les etudiants)
    public List<Etudiant> rechercher(String motCle) throws SQLException {
        String sql = "SELECT * FROM etudiant "
                   + "WHERE nom LIKE ? OR prenom LIKE ? OR cin LIKE ? "
                   + "ORDER BY nom, prenom";

        List<Etudiant> liste = new ArrayList<>();

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String motif = "%" + motCle + "%";
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(creerEtudiant(rs));
                }
            }
        }
        return liste;
    }

    // Ajouter un etudiant (l'identifiant est genere par MySQL)
    public void ajouter(Etudiant e) throws SQLException {
        String sql = "INSERT INTO etudiant "
                   + "(nom, prenom, cin, date_naissance, telephone, email, adresse) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getCin());
            ps.setDate(4, Date.valueOf(e.getDateNaissance()));
            ps.setString(5, e.getTelephone());
            ps.setString(6, e.getEmail());
            ps.setString(7, e.getAdresse());
            ps.executeUpdate();
        }
    }

    // Modifier un etudiant existant
    public void modifier(Etudiant e) throws SQLException {
        String sql = "UPDATE etudiant SET nom = ?, prenom = ?, cin = ?, "
                   + "date_naissance = ?, telephone = ?, email = ?, adresse = ? "
                   + "WHERE id_etudiant = ?";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getCin());
            ps.setDate(4, Date.valueOf(e.getDateNaissance()));
            ps.setString(5, e.getTelephone());
            ps.setString(6, e.getEmail());
            ps.setString(7, e.getAdresse());
            ps.setInt(8, e.getId());
            ps.executeUpdate();
        }
    }

    // Supprimer un etudiant
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM etudiant WHERE id_etudiant = ?";

        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Verifier si un CIN est deja utilise par un AUTRE etudiant
    // (pour un nouvel etudiant, on passe 0 comme idExclu)
    public boolean existeCin(String cin, int idExclu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM etudiant "
                   + "WHERE cin = ? AND id_etudiant <> ?";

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

    // Nombre total d'etudiants (sera utilise par le tableau de bord)
    public int compter() throws SQLException {
        try (Connection cn = Connexion.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM etudiant");
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    // Transforme une ligne SQL en objet Etudiant
    private Etudiant creerEtudiant(ResultSet rs) throws SQLException {
        return new Etudiant(
            rs.getInt("id_etudiant"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("cin"),
            rs.getDate("date_naissance").toLocalDate(),
            rs.getString("telephone"),
            rs.getString("email"),
            rs.getString("adresse"));
    }
}
