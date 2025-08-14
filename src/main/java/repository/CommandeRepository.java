package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import entities.Commande;

public class CommandeRepository {

    private Connection MyDataBase;

    // Constructeur : connexion à la DB
    public CommandeRepository() {
        try {
            MyDataBase = DataBase.connectDB();
        } catch (SQLException e) {
            System.err.println("Erreur de connexion à la base de données dans CommandeRepository: " + e.getMessage());
        }
    }

    // Ajouter une commande
    public void insertCommande(Commande commande) throws SQLException {
        String sql = "INSERT INTO Commande (dateCommande, total, idClient) VALUES (?, ?, ?)";
        try (PreparedStatement ps = MyDataBase.prepareStatement(sql)) {
            ps.setDate(1, commande.getDateCommande());
            ps.setDouble(2, commande.getTotal());
            ps.setInt(3, commande.getIdClient());
            ps.executeUpdate();
        }
    }

    // Récupérer une commande par ID (version simple)
    public Commande getById(int id) {
        Commande commande = null;
        String sql = "SELECT id, dateCommande, total, idClient FROM Commande WHERE id = ?";
        try (PreparedStatement ps = MyDataBase.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    commande = new Commande(
                        rs.getInt("id"),
                        rs.getDate("dateCommande"),
                        rs.getDouble("total"),
                        rs.getInt("idClient")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return commande;
    }

    // Récupérer une commande par ID (findById)
    public Commande findById(int id) {
        Commande commande = null;
        String sql = "SELECT id, dateCommande, total, idClient FROM Commande WHERE id = ?";
        try (PreparedStatement stmt = MyDataBase.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    commande = new Commande(
                        rs.getInt("id"),
                        rs.getDate("dateCommande"),
                        rs.getDouble("total"),
                        rs.getInt("idClient")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return commande;
    }

    // Liste de toutes les commandes
    public List<Commande> getCommandeList() {
        List<Commande> commandes = new ArrayList<>();
        String sql = "SELECT id, dateCommande, total, idClient FROM Commande";
        try (PreparedStatement ps = MyDataBase.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                commandes.add(new Commande(
                    rs.getInt("id"),
                    rs.getDate("dateCommande"),
                    rs.getDouble("total"),
                    rs.getInt("idClient")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return commandes;
    }

    // Mettre à jour une commande
    public void updateCommande(Commande commande) throws SQLException {
        String sql = "UPDATE Commande SET dateCommande = ?, total = ?, idClient = ? WHERE id = ?";
        try (PreparedStatement ps = MyDataBase.prepareStatement(sql)) {
            ps.setDate(1, commande.getDateCommande());
            ps.setDouble(2, commande.getTotal());
            ps.setInt(3, commande.getIdClient());
            ps.setInt(4, commande.getId());
            ps.executeUpdate();
        }
    }

    // Supprimer une commande
    public void deleteCommande(int id) throws SQLException {
        String sql = "DELETE FROM Commande WHERE id = ?";
        try (PreparedStatement ps = MyDataBase.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int countCommandesCeMois() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Commande WHERE EXTRACT(MONTH FROM dateCommande) = EXTRACT(MONTH FROM CURRENT_DATE) AND EXTRACT(YEAR FROM dateCommande) = EXTRACT(YEAR FROM CURRENT_DATE)";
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
        
           // Inside your CommandeRepository.java file
// ...
private Connection getConnection() throws SQLException {
    return DataBase.connectDB();
}
// ...
            public List<Commande> getRecentCommandes(int limit) throws SQLException {
                List<Commande> commandes = new ArrayList<>();
                // Requête SQL pour sélectionner les commandes les plus récentes
                String sql = "SELECT * FROM Commande ORDER BY dateCommande DESC LIMIT ?";
            
                try (Connection con = getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, limit);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Commande commande = new Commande();
                            commande.setId(rs.getInt("id"));
                            commande.setIdClient(rs.getInt("idClient"));
                            commande.setDate(rs.getDate("dateCommande"));
                            commande.setTotal(rs.getDouble("total"));
                            // Assurez-vous d'avoir une colonne 'statut' dans votre table
                            commande.setStatut(rs.getString("statut")); 
                            commandes.add(commande);
                        }
                    }
                }
                return commandes;
            }
}
