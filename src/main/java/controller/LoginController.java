package controller;

import java.io.IOException;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/user-login")
public class LoginController extends HttpServlet { 

    private TemplateEngine templateEngine;
    private JakartaServletWebApplication webApplication;

    @Override
    public void init() throws ServletException {
    ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
    templateResolver.setPrefix("templates/"); // chemin relatif aux resources du classpath
    templateResolver.setSuffix(".html");
    templateResolver.setTemplateMode("HTML");
    templateResolver.setCharacterEncoding("UTF-8");

    templateEngine = new TemplateEngine();
    templateEngine.setTemplateResolver(templateResolver);

    webApplication = JakartaServletWebApplication.buildApplication(this.getServletContext());
}

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");

        IWebExchange iWebExchange = webApplication.buildExchange(req, resp);
        WebContext webContext = new WebContext(iWebExchange);

        // Exemple de variable passée au template
        // webContext.setVariable("error", req.getParameter("error"));

        templateEngine.process("login", webContext, resp.getWriter());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Exemple : redirection après authentification
        resp.sendRedirect(req.getContextPath() + "/user");
    }
}
