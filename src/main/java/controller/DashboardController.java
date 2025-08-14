package controller;

import java.io.IOException;
import java.sql.SQLException;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ClientRepository;
import repository.CommandeRepository;
import repository.ProduitRepository;

@WebServlet("/dashboard")
public class DashboardController extends HttpServlet {

    private TemplateEngine templateEngine;
    private JakartaServletWebApplication webApplication;

    // Déclarez vos repositories ici pour récupérer les données
    private ClientRepository clientRepository = new ClientRepository();
    private ProduitRepository produitRepository = new ProduitRepository();
    private CommandeRepository commandeRepository = new CommandeRepository();

    @Override
    public void init() throws ServletException {
        // Initialisation de Thymeleaf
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
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Récupérer les données pour les statistiques du tableau de bord
            int totalClients = clientRepository.countAllClients();
            int produitsActifs = produitRepository.countProduitsActifs();
            int commandesCeMois = commandeRepository.countCommandesCeMois();
            double satisfactionClient = 97; // Exemple de donnée statique ou calculée

            // Créer le contexte Thymeleaf pour y stocker les données
            WebContext context = new WebContext(webApplication.buildExchange(request, response));
            context.setVariable("totalClients", totalClients);
            context.setVariable("produitsActifs", produitsActifs);
            context.setVariable("commandesCeMois", commandesCeMois);
            context.setVariable("satisfactionClient", satisfactionClient + "%");
            
            // Récupérer les commandes récentes
            context.setVariable("commandesRecentes", commandeRepository.getRecentCommandes(5));

            // Afficher la page dashboard.html
            templateEngine.process("dashboard", context, response.getWriter());
            
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de base de données : " + e.getMessage());
        }
    }
}