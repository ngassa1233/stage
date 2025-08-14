package entities;

import java.sql.Date; // Importez java.sql.Date

public class Commande {
    private int id;
    private Date dateCommande;
    private double total;
    private int idClient; // Clé étrangère vers le client
        private Date date;
                private String statut;
            
                // Constructeur par défaut (important pour les frameworks)
                public Commande() {
                }
            
                // Constructeur pour créer une nouvelle commande (sans ID initialement)
                public Commande(Date dateCommande, double total, int idClient) {
                    this.dateCommande = dateCommande;
                    this.total = total;
                    this.idClient = idClient;
                }
            
                // Constructeur complet (utile lors de la récupération depuis la BD)
                public Commande(int id, Date dateCommande, double total, int idClient) {
                    this.id = id;
                    this.dateCommande = dateCommande;
                    this.total = total;
                    this.idClient = idClient;
                }
            
                // Getters et Setters
            
                public int getId() {
                    return id;
                }
            
                public void setId(int id) {
                    this.id = id;
                }
            
                public Date getDateCommande() {
                    return dateCommande;
                }
            
                public void setDateCommande(Date dateCommande) {
                    this.dateCommande = dateCommande;
                }
            
                public double getTotal() {
                    return this. total;
                }
            
                public void setTotal(double total) {
                    this.total = total;
                }
            
                public int getIdClient() {
                    return idClient;
                }
            
                public void setIdClient(int idClient) {
                    this.idClient = idClient;
                }
            
                @Override
                public String toString() {
                    return "Commande{" +
                            "id=" + id +
                            ", dateCommande=" + dateCommande +
                            ", total=" + total +
                            ", idClient=" + idClient +
                            '}';
                }
            
                public void setDate(Date date) {
                    this.date = date ;
                }
            
                public Date getDate() {
                    return this.date; // Supposons que tu as une variable de champ 'date'
            }
            public String getStatut() {
                return this.statut;
                    }
                
                    public void setStatut(String statut) {
                this.statut = statut;
    }

}
