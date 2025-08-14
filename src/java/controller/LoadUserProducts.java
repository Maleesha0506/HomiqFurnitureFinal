package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadUserProducts", urlPatterns = {"/LoadUserProducts"})
public class LoadUserProducts extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        HttpSession ses = request.getSession();
        if (ses.getAttribute("user") == null) {
            responseObject.addProperty("message", "Please sign in to view your products.");
        } else {
            User user = (User) ses.getAttribute("user");

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria cr = s.createCriteria(Product.class);
            cr.add(Restrictions.eq("user", user));
            cr.addOrder(Order.desc("id"));

            List<Product> userProducts = cr.list();

            // Set unnecessary fields to null to avoid circular references and reduce payload size
            for (Product p : userProducts) {
                p.setUser(null);
            }

            Gson gson = new Gson();
            responseObject.add("products", gson.toJsonTree(userProducts));
            responseObject.addProperty("status", true);

            s.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(responseObject));
    }
}
