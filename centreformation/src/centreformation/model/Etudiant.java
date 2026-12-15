package centreformation.model;

import java.time.LocalDate;

/**
 * Classe modele : represente une ligne de la table "etudiant".
 * Les noms des getters (getNom, getCin...) sont utilises par la
 * TableView pour remplir ses colonnes.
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
}
