package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.thymeleaf.TemplateEngine; // Importez java.sql.Date pour la date d'ajout
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import entities.Produit;
import jakarta.servlet.ServletException; // Assurez-vous d'avoir une classe Produit
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ProduitRepository;

@WebServlet("/produit/*") // Assurez-vous que le chemin correspond à votre configuration

public class ProduitController extends HttpServlet {
    public ProduitRepository produitRepository; 
    private TemplateEngine templateEngine;
    private JakartaServletWebApplication webApplication;


    @Override
    public void init() throws ServletException {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");
        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
        webApplication = JakartaServletWebApplication.buildApplication(this.getServletContext());

        // Initialisation de ProduitRepository
        produitRepository = new ProduitRepository(); 
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();

        if ("/list".equals(path) || path == null) { // Gérer /produit/list et /produit/
            listProduits(req, resp);
        } else if ("/form".equals(path)) {
            getProduitForm(req, resp); 
        } else if (path != null && path.startsWith("/edit/")) {
            editProduit(req, resp, path);
        } else if (path != null && path.startsWith("/delete/")) {
            deleteProduit(req, resp, path);
        } else {
            System.out.println("Chemin non pris en charge: " + path);
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ressource non trouvée");
        }
    }
    

    // Méthode pour lister les produits
    public void listProduits(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Produit> produits = produitRepository.getProduitList();
            
            IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
            WebContext webContext = new WebContext(iWebExchange);
            webContext.setVariable("listProduits", produits);
            
            templateEngine.process("produits", webContext, resp.getWriter());
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur lors de la récupération des produits.");
        }
    }

    protected void getProduitForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);
        // Si vous modifiez un produit, vous devrez charger ses données ici et les passer au contexte
        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            try {
                int id = Integer.parseInt(idParam);
                Produit produit = produitRepository.getProduitById(id);
                webContext.setVariable("produit", produit);
            } catch (SQLException | NumberFormatException e) {
                e.printStackTrace();
                // Gérer l'erreur, par exemple logger ou envoyer une erreur HTTP
            }
        }
        templateEngine.process("produit_form", webContext, resp.getWriter()); // Nom de votre template de formulaire
    }

    protected void editProduit(HttpServletRequest req, HttpServletResponse resp, String path) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            Produit produit = produitRepository.getProduitById(id);
            if (produit == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit non trouvé pour l'édition.");
                return;
            }
            IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
            WebContext webContext = new WebContext(iWebExchange);
            webContext.setVariable("produit", produit);
            templateEngine.process("produit_form", webContext, resp.getWriter()); // Votre page de formulaire d'édition
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de produit invalide ou erreur lors de la récupération pour l'édition.");
        }
    }
    
    protected void deleteProduit(HttpServletRequest req, HttpServletResponse resp, String path) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            produitRepository.deleteProduit(id);
            resp.sendRedirect(req.getContextPath() + "/produit/list"); // Rediriger après suppression
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de produit invalide ou erreur de suppression.");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/form".equals(path)) {
            // Récupérer les paramètres du formulaire
            String idParam = req.getParameter("id");
            String nom = req.getParameter("nom");
            String description = req.getParameter("description");
            double prix = Double.parseDouble(req.getParameter("prix"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));
            String categorie = req.getParameter("categorie");

            try {
                // Générer la date actuelle pour l'insertion
                java.sql.Date currentDate = new java.sql.Date(System.currentTimeMillis());

                if (idParam != null && !idParam.isEmpty()) {
                    int id = Integer.parseInt(idParam);
                    // Pour la mise à jour, récupérez la date d'ajout existante
                    Produit existingProduit = produitRepository.getProduitById(id);
                    if (existingProduit != null) {
                        // Utilisez la date d'ajout originale pour la mise à jour
                        produitRepository.updateProduit(id, nom, description, prix, quantite, categorie, existingProduit.getDateAjout());
                    } else {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit à mettre à jour non trouvé.");
                        return;
                    }
                } else {
                    // Pour l'ajout, utilisez la date actuelle
                    produitRepository.insertProduit(nom, description, prix, quantite, categorie, currentDate); // Correction : appel à insertProduit
                }
                resp.sendRedirect(req.getContextPath() + "/produit/list"); // Rediriger vers la liste après ajout/update
            } catch (SQLException | NumberFormatException e) {
                e.printStackTrace();
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur lors de l'enregistrement du produit.");
            }
        } else {
             System.out.println("Méthode POST non prise en charge pour ce chemin: " + path);
             resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Méthode POST non autorisée pour ce chemin.");
        }
    }
    
}