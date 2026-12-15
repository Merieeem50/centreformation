package centreformation.model;

/**
 * Classe modele : represente une ligne de la table "formation".
 * "nomFormateur" n'est pas une colonne de la table : il vient d'une
 * jointure avec "formateur", pour l'afficher dans le tableau.
 */
public class Formation {

    private int id;
    private String intitule;
    private String description;
    private String domaine;
    private int dureeHeures;
    private double prix;
    private int capaciteMax;
    private int idFormateur;
    private String nomFormateur;

    public Formation(int id, String intitule, String description, String domaine,
                     int dureeHeures, double prix, int capaciteMax,
                     int idFormateur, String nomFormateur) {
        this.id = id;
        this.intitule = intitule;
        this.description = description;
        this.domaine = domaine;
        this.dureeHeures = dureeHeures;
        this.prix = prix;
        this.capaciteMax = capaciteMax;
        this.idFormateur = idFormateur;
        this.nomFormateur = nomFormateur;
    }

    // Constructeur court : utilise par la liste deroulante des inscriptions
    public Formation(int id, String intitule) {
        this(id, intitule, "", "", 0, 0, 0, 0, "");
    }

    public int getId() {
        return id;
    }

    public String getIntitule() {
        return intitule;
    }

    public String getDescription() {
        return description;
    }

    public String getDomaine() {
        return domaine;
    }

    public int getDureeHeures() {
        return dureeHeures;
    }

    public double getPrix() {
        return prix;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public int getIdFormateur() {
        return idFormateur;
    }

    public String getNomFormateur() {
        return nomFormateur;
    }

    // Texte affiche dans une liste deroulante (ComboBox)
    @Override
    public String toString() {
        return intitule;
    }
}
