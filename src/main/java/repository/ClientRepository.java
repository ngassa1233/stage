package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import entities.Client;

public class ClientRepository {

    // Méthode pour récupérer la connexion
    private Connection getConnection() throws SQLException {
        return DataBase.connectDB();
    }

    // Récupérer un client par ID
    public Client findById(int id) {
        Client client = null;
        String sql = "SELECT id, nom, prenom, email FROM Client WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    client = new Client();
                    client.setId(rs.getInt("id"));
                    client.setNom(rs.getString("nom"));
                    client.setPrenom(rs.getString("prenom"));
                    client.setEmail(rs.getString("email"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return client;
    }

    // Alias pour compatibilité avec l'ancien code
    public Client getClientById(int idClient) {
        return findById(idClient);
    }

    // Liste de tous les clients
    public List<Client> getClientList() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, email FROM Client";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Client client = new Client();
                client.setId(rs.getInt("id"));
                client.setNom(rs.getString("nom"));
                client.setPrenom(rs.getString("prenom"));
                client.setEmail(rs.getString("email"));
                clients.add(client);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clients;
    }

    // Créer ou mettre à jour un client
    public int saveClient(Client client) {
        if (client.getId() == 0) {
            // Création
            String sql = "INSERT INTO Client (nom, prenom, email) VALUES (?, ?, ?)";
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, client.getNom());
                ps.setString(2, client.getPrenom());
                ps.setString(3, client.getEmail());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        client.setId(keys.getInt(1));
                        return client.getId();
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            // Mise à jour
            String sql = "UPDATE Client SET nom = ?, prenom = ?, email = ? WHERE id = ?";
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, client.getNom());
                ps.setString(2, client.getPrenom());
                ps.setString(3, client.getEmail());
                ps.setInt(4, client.getId());
                ps.executeUpdate();
                return client.getId();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return 0;
    }

    // Supprimer un client
    public void deleteClient(int id) {
        String sql = "DELETE FROM Client WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int countAllClients() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Client";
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
    
}
