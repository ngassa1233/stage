package controller;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import entities.Client;
import entities.Commande;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ClientRepository;
import repository.CommandeRepository;

@WebServlet("/commande/*")
public class CommandeController extends HttpServlet {
    private CommandeRepository commandeRepository;
    private ClientRepository clientRepository;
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

        commandeRepository = new CommandeRepository();
        clientRepository = new ClientRepository();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();

        if (path == null || "/list".equals(path)) {
            listCommandes(req, resp);
        } else if ("/form".equals(path)) {
            getCommandeForm(req, resp);
        } else if (path.startsWith("/edit/")) {
            try {
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                resp.sendRedirect(req.getContextPath() + "/commande/form?id=" + id);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de commande invalide pour l'édition.");
            }
        } else if (path.startsWith("/delete/")) {
            deleteCommande(req, resp, path);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ressource Commande non trouvée");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/form".equals(path)) {
            String idParam = req.getParameter("id");
            String totalParam = req.getParameter("total");
            String idClientParam = req.getParameter("idClient");

            try {
                double total = Double.parseDouble(totalParam);
                int idClient = Integer.parseInt(idClientParam);

                if (idParam != null && !idParam.isEmpty()) {
                    int id = Integer.parseInt(idParam);
                    Commande existingCommande = commandeRepository.getById(id);
                    if (existingCommande != null) {
                        Commande commandeToUpdate = new Commande(id, existingCommande.getDateCommande(), total, idClient);
                        commandeRepository.updateCommande(commandeToUpdate);
                    } else {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Commande à mettre à jour non trouvée.");
                        return;
                    }
                } else {
                    Date currentDate = new Date(System.currentTimeMillis());
                    Commande nouvelleCommande = new Commande(currentDate, total, idClient);
                    commandeRepository.insertCommande(nouvelleCommande);
                }
                resp.sendRedirect(req.getContextPath() + "/commande/list");
            } catch (SQLException | NumberFormatException e) {
                e.printStackTrace();
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Erreur lors de l'enregistrement de la commande: " + e.getMessage());
            }
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Méthode POST non autorisée pour ce chemin.");
        }
    }

    private void listCommandes(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);
        List<Commande> commandes = commandeRepository.getCommandeList();
        webContext.setVariable("commandes", commandes);
        templateEngine.process("commande_list", webContext, resp.getWriter());
    }

    private void getCommandeForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);

        String idParam = req.getParameter("id");
        Commande commande = null;
        boolean isEdit = false;

        if (idParam != null && !idParam.isEmpty()) {
            try {
                int id = Integer.parseInt(idParam);
                commande = commandeRepository.getById(id);
                if (commande != null) {
                    isEdit = true;
                } else {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Commande non trouvée pour l'édition.");
                    return;
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de commande invalide.");
                return;
            }
        }

        List<Client> clients = clientRepository.getClientList();
        webContext.setVariable("clients", clients);

        webContext.setVariable("commande", commande);
        webContext.setVariable("isEdit", isEdit);

        templateEngine.process("commande_form", webContext, resp.getWriter());
    }

    private void deleteCommande(HttpServletRequest req, HttpServletResponse resp, String path) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            commandeRepository.deleteCommande(id);
            resp.sendRedirect(req.getContextPath() + "/commande/list");
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur lors de la suppression de la commande.");
        }
    }
}
