package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import entities.LigneCommande;

public class LigneCommandeRepository {

    private Connection getConnection() throws SQLException {
        return DataBase.connectDB();
    }

    // Récupérer toutes les lignes d'une commande
    public List<LigneCommande> getByCommande(int idCommande) {
        List<LigneCommande> lignes = new ArrayList<>();
        String sql = "SELECT * FROM LigneCommande WHERE idCommande=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneCommande ligne = new LigneCommande();
                    ligne.setId(rs.getInt("id"));
                    ligne.setIdCommande(rs.getInt("idCommande"));
                    ligne.setIdProduit(rs.getInt("idProduit"));
                    ligne.setQuantite(rs.getInt("quantite"));
                    ligne.setPrixUnitaire(rs.getDouble("prixUnitaire"));
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lignes;
    }

    // Récupérer une ligne de commande par son ID
    public LigneCommande findById(int id) {
        LigneCommande ligne = null;
        String sql = "SELECT * FROM LigneCommande WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ligne = new LigneCommande();
                    ligne.setId(rs.getInt("id"));
                    ligne.setIdCommande(rs.getInt("idCommande"));
                    ligne.setIdProduit(rs.getInt("idProduit"));
                    ligne.setQuantite(rs.getInt("quantite"));
                    ligne.setPrixUnitaire(rs.getDouble("prixUnitaire"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ligne;
    }

    // Insérer une nouvelle ligne de commande
    public void insertLigneCommande(LigneCommande ligne) {
        String sql = "INSERT INTO LigneCommande (idCommande, idProduit, quantite, prixUnitaire) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ligne.getIdCommande());
            ps.setInt(2, ligne.getIdProduit());
            ps.setInt(3, ligne.getQuantite());
            ps.setDouble(4, ligne.getPrixUnitaire());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Supprimer une ligne de commande
    public void delete(int id) {
        String sql = "DELETE FROM LigneCommande WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Mettre à jour une ligne de commande
    public void update(LigneCommande ligne) {
        String sql = "UPDATE LigneCommande SET idCommande=?, idProduit=?, quantite=?, prixUnitaire=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ligne.getIdCommande());
            ps.setInt(2, ligne.getIdProduit());
            ps.setInt(3, ligne.getQuantite());
            ps.setDouble(4, ligne.getPrixUnitaire());
            ps.setInt(5, ligne.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<LigneCommande> findAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    public void create(LigneCommande ligne) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'create'");
    }

    public List<LigneCommande> findByCommandeId(int idCommande) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByCommandeId'");
    }
}
