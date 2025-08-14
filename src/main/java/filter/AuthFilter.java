package filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Filtre de sécurité qui empêche l'accès aux pages sensibles si l'utilisateur n'est pas connecté.
 */
@WebFilter(urlPatterns = {"/clients", "/produits", "/commandes"})
public class AuthFilter implements Filter {

    /**
     * Méthode principale du filtre qui intercepte les requêtes ciblées.
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        
        // On cast les requêtes en HttpServletRequest et HttpServletResponse pour gérer la session et la redirection
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // On récupère la session si elle existe (false = ne pas créer de nouvelle session si elle n'existe pas)
        HttpSession session = req.getSession(false);

        // Vérifie si l'utilisateur est connecté : session non nulle et attribut "user" présent
        boolean loggedIn = (session != null && session.getAttribute("user") != null);

        if (loggedIn) {
            // L'utilisateur est connecté, on laisse passer la requête
            chain.doFilter(request, response);
        } else {
            // L'utilisateur n'est pas connecté, on le redirige vers la page de login
            res.sendRedirect("login");
        }
    }
}

