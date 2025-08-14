package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import entities.LigneCommande;
import entities.Produit;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.LigneCommandeRepository;
import repository.ProduitRepository;

@WebServlet("/lignecommande/*")
public class LigneCommandeController extends HttpServlet {

    private LigneCommandeRepository ligneCommandeRepository; 
    private ProduitRepository produitRepository;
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

        ligneCommandeRepository = new LigneCommandeRepository();
        produitRepository = new ProduitRepository(); // Ajouter le repository Produit
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();

        if ("/list".equals(path) || path == null) {
            try {
                listLignes(req, resp);
            } catch (ServletException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else if ("/form".equals(path)) {
            try {
                getLigneForm(req, resp);
            } catch (ServletException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else if (path != null && path.startsWith("/edit/")) {
            try {
                editLigne(req, resp, path);
            } catch (ServletException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else if (path != null && path.startsWith("/delete/")) {
            deleteLigne(req, resp, path);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ressource non trouvée");
        }
    }

    private void listLignes(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        List<LigneCommande> lignes = ligneCommandeRepository.findAll();

        // Remplir l'objet Produit pour chaque LigneCommande
        for (LigneCommande ligne : lignes) {
            Produit produit = produitRepository.findById(ligne.getIdProduit());
            ligne.setProduit(produit);
        }

        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);
        webContext.setVariable("listLignes", lignes); // Variable Thymeleaf
        templateEngine.process("lignecommande_list", webContext, resp.getWriter());
    }

    private void getLigneForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);

        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            try {
                int id = Integer.parseInt(idParam);
                LigneCommande ligne = ligneCommandeRepository.findById(id);

                // Remplir le produit pour le formulaire
                if (ligne != null) {
                    Produit produit = produitRepository.findById(ligne.getIdProduit());
                    ligne.setProduit(produit);
                }

                webContext.setVariable("ligne", ligne);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        templateEngine.process("lignecommande_form", webContext, resp.getWriter());
    }

    private void editLigne(HttpServletRequest req, HttpServletResponse resp, String path) throws ServletException, IOException, SQLException {
        try {
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            LigneCommande ligne = ligneCommandeRepository.findById(id);
            if (ligne == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ligne non trouvée.");
                return;
            }

            // Remplir le produit
            Produit produit = produitRepository.findById(ligne.getIdProduit());
            ligne.setProduit(produit);

            IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
            WebContext webContext = new WebContext(iWebExchange);
            webContext.setVariable("ligne", ligne);
            templateEngine.process("lignecommande_form", webContext, resp.getWriter());
        } catch (NumberFormatException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID invalide ou erreur lors de l'édition.");
        }
    }

    private void deleteLigne(HttpServletRequest req, HttpServletResponse resp, String path) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            ligneCommandeRepository.delete(id);
            resp.sendRedirect(req.getContextPath() + "/lignecommande/list");
        } catch (NumberFormatException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID invalide ou erreur lors de la suppression.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/form".equals(path)) {
            try {
                String idParam = req.getParameter("id");
                int id = idParam != null && !idParam.isEmpty() ? Integer.parseInt(idParam) : 0;
                int idCommande = Integer.parseInt(req.getParameter("idCommande"));
                int idProduit = Integer.parseInt(req.getParameter("idProduit"));
                int quantite = Integer.parseInt(req.getParameter("quantite"));
                double prixUnitaire = Double.parseDouble(req.getParameter("prixUnitaire"));

                LigneCommande ligne = new LigneCommande();
                ligne.setId(id);
                ligne.setIdCommande(idCommande);
                ligne.setIdProduit(idProduit);
                ligne.setQuantite(quantite);
                ligne.setPrixUnitaire(prixUnitaire);

                if (id == 0) {
                    ligneCommandeRepository.create(ligne);
                } else {
                    ligneCommandeRepository.update(ligne);
                }

                resp.sendRedirect(req.getContextPath() + "/lignecommande/list");
            } catch (NumberFormatException e) {
                e.printStackTrace();
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur lors de l'enregistrement de la ligne.");
            }
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Méthode POST non autorisée pour ce chemin.");
        }
    }
}
