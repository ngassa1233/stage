package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import entities.Client;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ClientRepository;

@WebServlet("/client/*")
public class ClientController extends HttpServlet {

    private ClientRepository clientRepository = new ClientRepository();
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
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();

        try {
            if (path == null || "/".equals(path) || "/list".equals(path)) {
                listClients(req, resp);
            } else if ("/form".equals(path)) {
                showAddForm(req, resp);
            } else if (path.startsWith("/edit/")) {
                showEditForm(req, resp, path.substring("/edit/".length()));
            } else if (path.startsWith("/delete/")) {
                deleteClient(req, resp, path.substring("/delete/".length()));
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Chemin non pris en charge: " + path);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de base de données: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        String nom = req.getParameter("nom");
        String prenom = req.getParameter("prenom");
        String email = req.getParameter("email");

        Client client = new Client();
        if (idParam != null && !idParam.isEmpty()) {
            client.setId(Integer.parseInt(idParam)); // Mise à jour
        }
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(email);

        clientRepository.saveClient(client); // Création ou mise à jour
        resp.sendRedirect(req.getContextPath() + "/client/list");
    }

    private void listClients(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        List<Client> listClients = clientRepository.getClientList();
        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);
        webContext.setVariable("listClients", listClients);
        templateEngine.process("clients", webContext, resp.getWriter());
    }

    private void showAddForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);
        webContext.setVariable("client", new Client());
        webContext.setVariable("isEdit", false);
        templateEngine.process("form", webContext, resp.getWriter());
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp, String idString) throws ServletException, IOException, SQLException {
        int clientId = Integer.parseInt(idString);
        Client client = clientRepository.findById(clientId);
        if (client == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Client introuvable pour l'ID: " + clientId);
            return;
        }
        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);
        webContext.setVariable("client", client);
        webContext.setVariable("isEdit", true);
        templateEngine.process("form", webContext, resp.getWriter());
    }

    private void deleteClient(HttpServletRequest req, HttpServletResponse resp, String idString) throws ServletException, IOException, SQLException {
        int clientId = Integer.parseInt(idString);
        clientRepository.deleteClient(clientId);
        resp.sendRedirect(req.getContextPath() + "/client/list");
    }
}
