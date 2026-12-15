package centreformation.model;

import java.time.LocalDate;

/**
 * Classe modele : represente une ligne de la table "etudiant".
 * Les getters (getNom, getCin...) servent a remplir les colonnes du tableau.
 */
public class Etudiant {

    private int id;
    private String nom;
    private String prenom;
    private String cin;
    private LocalDate dateNaissance;
    private String telephone;
    private String email;
    private String adresse;

    public Etudiant(int id, String nom, String prenom, String cin,
                    LocalDate dateNaissance, String telephone,
                    String email, String adresse) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.cin = cin;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.email = email;
        this.adresse = adresse;
    }

    // Constructeur court : utilise par la liste deroulante des inscriptions
    public Etudiant(int id, String nom, String prenom, String cin) {
        this(id, nom, prenom, cin, null, "", "", "");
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

    public String getCin() {
        return cin;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    public String getAdresse() {
        return adresse;
    }

    // Texte affiche dans une liste deroulante (ComboBox)
    @Override
    public String toString() {
        return prenom + " " + nom + " (" + cin + ")";
    }
}
