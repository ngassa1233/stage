package controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import entities.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.UserRepository;

@WebServlet("/user")
public class UserController extends HttpServlet {

    private UserRepository userRepository;

    @Override
    public void init() throws ServletException {
        try {
            // Connexion à la BD e-commerce
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://172.17.0.3:3306/e-commerce",
                    "vanelle", "vanelle" // ⚠️ Adapter utilisateur/mot de passe MySQL
            );
            userRepository = new UserRepository();
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException("Erreur connexion BD", e);
        }
    }

    // Gestion POST (inscription / connexion)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("register".equalsIgnoreCase(action)) {
            registerUser(request, response);
        } else if ("login".equalsIgnoreCase(action)) {
            loginUser(request, response);
        } else {
            response.sendRedirect("error.jsp");
        }
    }
// Dans votre UserController.java
@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    // Redirige l'utilisateur vers la page de connexion
    response.sendRedirect("login.html"); 
}
    // 🔹 Inscription
    private void registerUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        // Hachage du mot de passe
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        User user = new User(username, hashedPassword, role);

        try {
            userRepository.addUser(user);
            response.sendRedirect("login.jsp?success=1");
        } catch (SQLException e) {
            throw new ServletException("Erreur enregistrement utilisateur", e);
        }
    }

    // 🔹 Connexion
    private void loginUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            User user = userRepository.getUserByUsername(username);

            if (user != null && BCrypt.checkpw(password, user.getPassword())) {
                HttpSession session = request.getSession();
                session.setAttribute("loggedUser", user);
                response.sendRedirect("dashboard.jsp");
            } else {
                response.sendRedirect("login.jsp?error=1");
            }
        } catch (SQLException e) {
            throw new ServletException("Erreur connexion utilisateur", e);
        }
    }
}
