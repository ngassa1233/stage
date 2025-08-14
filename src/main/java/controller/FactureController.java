package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import entities.Client;
import entities.Commande;
import entities.LigneCommande;
import entities.Produit;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ClientRepository;
import repository.CommandeRepository;
import repository.LigneCommandeRepository;
import repository.ProduitRepository;

@WebServlet("/facture/*")
public class FactureController extends HttpServlet {

    private CommandeRepository commandeRepo = new CommandeRepository();
    private ClientRepository clientRepo = new ClientRepository();
    private LigneCommandeRepository ligneCommandeRepo = new LigneCommandeRepository();
    private ProduitRepository produitRepo = new ProduitRepository();

    private TemplateEngine templateEngine;
    private JakartaServletWebApplication webApplication;

    @Override
    public void init() throws ServletException {
        // Initialisation de Thymeleaf
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/"); // Répertoire des templates
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");
        templateResolver.setCacheable(false);

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);

        webApplication = JakartaServletWebApplication.buildApplication(this.getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo(); // ex: "/3"
        if (pathInfo != null && pathInfo.length() > 1) {
            try {
                int commandeId = Integer.parseInt(pathInfo.substring(1));

                // Récupérer la commande
                Commande commande = commandeRepo.getById(commandeId);
                if (commande == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Commande introuvable");
                    return;
                }

                // Récupérer le client
                Client client = clientRepo.getClientById(commande.getIdClient());
                if (client == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Client introuvable");
                    return;
                }

                // Récupérer les lignes de commande
                List<LigneCommande> lignes = ligneCommandeRepo.getByCommande(commandeId);
               // Récupérer les lignes de commande

// Ligne de debug à ajouter
System.out.println("Nombre de lignes de commande trouvées : " + lignes.size());

// Compléter chaque ligne avec le produit correspondant
for (LigneCommande ligne : lignes) {
    Produit produit = produitRepo.getProduitById(ligne.getIdProduit());
    ligne.setProduit(produit);
}
                // Compléter chaque ligne avec le produit correspondant
                for (LigneCommande ligne : lignes) {
                    Produit produit = produitRepo.getProduitById(ligne.getIdProduit());
                    ligne.setProduit(produit);
                }
// ... dans le doGet() de FactureController
if (commande == null) {
    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Commande introuvable");
    return;
}

// Ajoute ces lignes de débogage
System.out.println("ID Commande : " + commande.getId());
System.out.println("Date Commande : " + commande.getDate()); // Vérifie si la date est null
System.out.println("Total Commande : " + commande.getTotal()); // Vérifie si le total est null

// ... le reste de ton code
                // Créer le contexte Thymeleaf
                WebContext context = new WebContext(webApplication.buildExchange(request, response));
                context.setVariable("commande", commande);
                context.setVariable("client", client);
                context.setVariable("ligneCommandes", lignes);

                // Générer la facture avec le template "facture.html"
                templateEngine.process("facture", context, response.getWriter());

            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de commande invalide");
            } catch (SQLException e) {
                e.printStackTrace();
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de base de données : " + e.getMessage());
            }
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Facture introuvable");
        }
    }
    
}
