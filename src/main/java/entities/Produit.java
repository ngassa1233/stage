package entities;

import java.sql.Date; // Assurez-vous d'utiliser java.sql.Date

public class Produit {
    private int id;
    private String nom;
    private String description;
    private double prix;
    private int quantite;
    private String categorie;
    private Date dateAjout; // Champ dateAjout de type java.sql.Date

    // Constructeur par défaut (nécessaire pour certaines frameworks/opérations)
    public Produit() {
    }

    // Constructeur complet avec ID (utile pour récupérer des produits existants)
    public Produit(int id, String nom, String description, double prix, int quantite, String categorie, Date dateAjout) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.quantite = quantite;
        this.categorie = categorie;
        this.dateAjout = dateAjout;
    }

    // Constructeur sans ID (utile pour l'ajout de nouveaux produits où l'ID est généré par la DB)
    public Produit(String nom, String description, double prix, int quantite, String categorie, Date dateAjout) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.quantite = quantite;
        this.categorie = categorie;
        this.dateAjout = dateAjout;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public double getPrix() {
        return prix;
    }

    public int getQuantite() {
        return quantite;
    }

    public String getCategorie() {
        return categorie;
    }

    public Date getDateAjout() {
        return dateAjout;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public void setDateAjout(Date dateAjout) {
        this.dateAjout = dateAjout;
    }

    // Méthode toString (utile pour le débogage)
    @Override
    public String toString() {
        return "Produit{" +
               "id=" + id +
               ", nom='" + nom + '\'' +
               ", description='" + description + '\'' +
               ", prix=" + prix +
               ", quantite=" + quantite +
               ", categorie='" + categorie + '\'' +
               ", dateAjout=" + dateAjout +
               '}';
    }
}