package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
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
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadCart", urlPatterns = {"/LoadCart"})
public class LoadCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonArray cartItemsArray = new JsonArray();
        double total = 0;
        int cartItemCount = 0;

        User user = (User) request.getSession().getAttribute("user");

        if (user != null) {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Criteria cr = s.createCriteria(Cart.class);
            cr.add(Restrictions.eq("user", user));
            List<Cart> cartList = cr.list();
            cartItemCount = cartList.size();
            for (Cart cart : cartList) {
                JsonObject item = new JsonObject();
                item.addProperty("id", cart.getProduct().getId());
                item.addProperty("name", cart.getProduct().getTitle());
                item.addProperty("price", cart.getProduct().getPrice());
                item.addProperty("qty", cart.getQty());
                double itemTotal = cart.getProduct().getPrice() * cart.getQty();
                item.addProperty("total", itemTotal);
                total += itemTotal;
                cartItemsArray.add(item);
            }
            s.close();
        } else {
            ArrayList<Cart> sessionList = (ArrayList<Cart>) request.getSession().getAttribute("sessionCart");
            if (sessionList != null) {
                cartItemCount = sessionList.size();
                for (Cart cart : sessionList) {
                    JsonObject item = new JsonObject();
                    item.addProperty("id", cart.getProduct().getId());
                    item.addProperty("name", cart.getProduct().getTitle());
                    item.addProperty("price", cart.getProduct().getPrice());
                    item.addProperty("qty", cart.getQty());
                    double itemTotal = cart.getProduct().getPrice() * cart.getQty();
                    item.addProperty("total", itemTotal);
                    total += itemTotal;
                    cartItemsArray.add(item);
                }
            }
        }

        JsonObject responseData = new JsonObject();
        responseData.add("items", cartItemsArray);
        responseData.addProperty("total", total);
        responseData.addProperty("itemCount", cartItemCount);

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseData));
    }
}
