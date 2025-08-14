package repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import entities.Produit;

public class ProduitRepository {

    /**
     * Méthode interne pour obtenir une connexion à la base de données.
     * Cette méthode centralise la logique de connexion.
     * @return L'objet Connection.
     * @throws SQLException Si une erreur SQL survient.
     */
    private Connection getConnection() throws SQLException {
        return DataBase.connectDB();
    }

    /**
     * Insère un nouveau produit dans la base de données.
     * @param nom Le nom du produit.
     * @param description La description du produit.
     * @param prix Le prix du produit.
     * @param quantite La quantité en stock du produit.
     * @param categorie La catégorie du produit.
     * @param dateAjout La date d'ajout du produit.
     * @throws SQLException Si une erreur SQL survient.
     */
    public void insertProduit(String nom, String description, double prix, int quantite, String categorie, Date dateAjout) throws SQLException {
        String sql = "INSERT INTO Produit (nom, description, prix, quantite, categorie, date_ajout) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql)) {
            preparedStatement.setString(1, nom);
            preparedStatement.setString(2, description);
            preparedStatement.setDouble(3, prix);
            preparedStatement.setInt(4, quantite);
            preparedStatement.setString(5, categorie);
            preparedStatement.setDate(6, dateAjout);
            preparedStatement.executeUpdate();
            System.out.println("Produit ajouté avec succès.");
        }
    }

    /**
     * Récupère la liste de tous les produits de la base de données.
     * @return Une liste d'objets Produit.
     * @throws SQLException Si une erreur SQL survient.
     */
    public List<Produit> getProduitList() throws SQLException {
        List<Produit> produitList = new ArrayList<>();
        String sql = "SELECT id, nom, description, prix, quantite, categorie, date_ajout FROM Produit";
        try (Connection con = getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                Produit produit = new Produit(
                    resultSet.getInt("id"),
                    resultSet.getString("nom"),
                    resultSet.getString("description"),
                    resultSet.getDouble("prix"),
                    resultSet.getInt("quantite"),
                    resultSet.getString("categorie"),
                    resultSet.getDate("date_ajout")
                );
                produitList.add(produit);
            }
        }
        return produitList;
    }

    /**
     * Récupère un produit par son ID.
     * @param id L'ID du produit à récupérer.
     * @return L'objet Produit correspondant à l'ID, ou null si non trouvé.
     * @throws SQLException Si une erreur SQL survient.
     */
    public Produit getProduitById(int id) throws SQLException {
        Produit produit = null;
        String sql = "SELECT id, nom, description, prix, quantite, categorie, date_ajout FROM Produit WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    produit = new Produit(
                        resultSet.getInt("id"),
                        resultSet.getString("nom"),
                        resultSet.getString("description"),
                        resultSet.getDouble("prix"),
                        resultSet.getInt("quantite"),
                        resultSet.getString("categorie"),
                        resultSet.getDate("date_ajout")
                    );
                }
            }
        }
        return produit;
    }

    /**
     * Met à jour un produit existant dans la base de données.
     * @param id L'ID du produit à mettre à jour.
     * @param nom Le nouveau nom du produit.
     * @param description La nouvelle description.
     * @param prix Le nouveau prix.
     * @param quantite La nouvelle quantité.
     * @param categorie La nouvelle catégorie.
     * @param dateAjout La nouvelle date d'ajout.
     * @throws SQLException Si une erreur SQL survient.
     */
    public void updateProduit(int id, String nom, String description, double prix, int quantite, String categorie, Date dateAjout) throws SQLException {
        String sql = "UPDATE Produit SET nom = ?, description = ?, prix = ?, quantite = ?, categorie = ?, date_ajout = ? WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql)) {
            preparedStatement.setString(1, nom);
            preparedStatement.setString(2, description);
            preparedStatement.setDouble(3, prix);
            preparedStatement.setInt(4, quantite);
            preparedStatement.setString(5, categorie);
            preparedStatement.setDate(6, dateAjout);
            preparedStatement.setInt(7, id);
            preparedStatement.executeUpdate();
            System.out.println("Produit mis à jour avec succès.");
        }
    }

    /**
     * Supprime un produit par son ID.
     * @param id L'ID du produit à supprimer.
     * @throws SQLException Si une erreur SQL survient.
     */
    public void deleteProduit(int id) throws SQLException {
        String sql = "DELETE FROM Produit WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
            System.out.println("Produit supprimé avec succès.");
        }
    }
    
    //---------------------------------------------------------
    // Méthodes pour le Dashboard
    //---------------------------------------------------------
    
    /**
     * Compte le nombre de produits en stock (quantite > 0).
     * @return Le nombre de produits actifs.
     * @throws SQLException Si une erreur SQL survient.
     */
    public int countProduitsActifs() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Produit WHERE quantite > 0";
        int count = 0;
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        }
        return count;
    }

    // Méthodes ajoutées pour la compatibilité avec d'autres classes
    // Ces méthodes sont nécessaires si d'autres parties de votre code les appellent.
    public Produit findById(int idProduit) throws SQLException {
        return getProduitById(idProduit);
    }
    
    public Produit getProduitById(String idProduit) throws SQLException {
        return getProduitById(Integer.parseInt(idProduit));
    }
}