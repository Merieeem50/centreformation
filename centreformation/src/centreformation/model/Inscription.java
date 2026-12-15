package centreformation.model;

import java.time.LocalDate;

/**
 * Classe modele : represente une ligne de la table "inscription".
 * "nomEtudiant" et "titreFormation" ne sont pas des colonnes de la table :
 * ils viennent de jointures, pour afficher des noms au lieu des numeros.
 */
public class Inscription {

    private int id;
    private LocalDate dateInscription;
    private LocalDate dateDebut;
    private String statut;
    private int idEtudiant;
    private int idFormation;
    private String nomEtudiant;
    private String titreFormation;

    public Inscription(int id, LocalDate dateInscription, LocalDate dateDebut,
                       String statut, int idEtudiant, int idFormation,
                       String nomEtudiant, String titreFormation) {
        this.id = id;
        this.dateInscription = dateInscription;
        this.dateDebut = dateDebut;
        this.statut = statut;
        this.idEtudiant = idEtudiant;
        this.idFormation = idFormation;
        this.nomEtudiant = nomEtudiant;
        this.titreFormation = titreFormation;
    }

    public int getId() {
        return id;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public String getStatut() {
        return statut;
    }

    public int getIdEtudiant() {
        return idEtudiant;
    }

    public int getIdFormation() {
        return idFormation;
    }

    public String getNomEtudiant() {
        return nomEtudiant;
    }

    public String getTitreFormation() {
        return titreFormation;
    }
}
