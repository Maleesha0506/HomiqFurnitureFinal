package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadCheckOutData", urlPatterns = {"/LoadCheckOutData"})
public class LoadCheckOutData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (user == null) {
            responseObject.addProperty("message", "user-not-logged-in");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria c1 = s.createCriteria(Cart.class);
            c1.add(Restrictions.eq("user", user));
            List<Cart> cartList = c1.list();

            if (cartList.isEmpty()) {
                responseObject.addProperty("message", "empty-cart");
            } else {
                Gson gson = new Gson();

                //load user address
                Criteria c2 = s.createCriteria(Address.class);
                c2.add(Restrictions.eq("user", user));
                c2.addOrder(Order.desc("id"));
                List<Address> addressList = c2.list();

                if (!addressList.isEmpty()) {
                    Address address = addressList.get(0);
//                    address.setCity(null);
//                    address.setUser(null);
                    responseObject.add("userAddress", gson.toJsonTree(address));
                }

                //load city list
                Criteria c3 = s.createCriteria(City.class);
                List<City> cityList = c3.list();
                responseObject.add("cityList", gson.toJsonTree(cityList));

                //load cart items
                JsonArray cartItems = new JsonArray();
                for (Cart cart : cartList) {
                    cart.getProduct().setUser(null);
                    cart.setUser(null);
                    cartItems.add(gson.toJsonTree(cart));
                }
                responseObject.add("cartList", cartItems);

                responseObject.addProperty("status", true);

            }
            s.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(responseObject));
    }

}
