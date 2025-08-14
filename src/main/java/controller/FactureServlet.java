package controller;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/facture")
public class FactureServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"facture_" + id + ".pdf\"");

        Document document = new Document();
        try {
            ServletOutputStream out = response.getOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("FACTURE N°: " + id));
            document.add(new Paragraph("Client: Jean Dupont"));
            document.add(new Paragraph("Produit: Ordinateur portable"));
            document.add(new Paragraph("Quantité: 1"));
            document.add(new Paragraph("Prix total: 1500 €"));

            document.close();
        } catch (DocumentException e) {
            e.printStackTrace();
        }
    }
}

