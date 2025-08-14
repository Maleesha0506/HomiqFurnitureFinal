package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.util.ArrayList;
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
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "UpdateCartServlet", urlPatterns = {"/UpdateCartServlet"})
public class UpdateCartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        String action = request.getParameter("action");
        String prIdStr = request.getParameter("prId");

        try {
            User user = (User) request.getSession().getAttribute("user");

            if (user != null) {
                // Logged-in user: modify database
                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();
                Transaction tr = s.beginTransaction();

                if ("remove".equals(action) && prIdStr != null) {
                    int prId = Integer.parseInt(prIdStr);
                    Criteria cr = s.createCriteria(Cart.class);
                    cr.add(Restrictions.eq("user", user));
                    cr.add(Restrictions.eq("product.id", prId));
                    Cart cartItem = (Cart) cr.uniqueResult();
                    if (cartItem != null) {
                        s.delete(cartItem);
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Item removed from cart.");
                    }
                } else if ("clear".equals(action)) {
                    Criteria cr = s.createCriteria(Cart.class);
                    cr.add(Restrictions.eq("user", user));
                    List<Cart> cartItems = cr.list();
                    for (Cart item : cartItems) {
                        s.delete(item);
                    }
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Cart cleared.");
                }
                tr.commit();
                s.close();
            } else {
                // Guest user: modify session
                HttpSession ses = request.getSession();
                ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sessionCart");

                if (sessionList != null) {
                    if ("remove".equals(action) && prIdStr != null) {
                        int prId = Integer.parseInt(prIdStr);
                        sessionList.removeIf(cart -> cart.getProduct().getId() == prId);
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Item removed from cart.");
                    } else if ("clear".equals(action)) {
                        sessionList.clear();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Cart cleared.");
                    }
                    ses.setAttribute("sessionCart", sessionList);
                }
            }
        } catch (Exception e) {
            responseObject.addProperty("message", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
