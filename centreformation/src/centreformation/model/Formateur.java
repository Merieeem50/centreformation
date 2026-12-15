package centreformation.model;

/**
 * Classe modele : represente une ligne de la table "formateur".
 */
public class Formateur {

    private int id;
    private String nom;
    private String prenom;
    private String specialite;
    private String telephone;
    private String email;

    public Formateur(int id, String nom, String prenom, String specialite,
                     String telephone, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.specialite = specialite;
        this.telephone = telephone;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getSpecialite() {
        return specialite;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    // Texte affiche dans une liste deroulante (ComboBox)
    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}
