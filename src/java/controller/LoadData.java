package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.Material;
import hibernate.HibernateUtil;
import hibernate.Subcategory;
import hibernate.Product;
import hibernate.Status;
import hibernate.Size;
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

@WebServlet(name = "LoadData", urlPatterns = {"/LoadData"})
public class LoadData extends HttpServlet {

    private static final int MAX_RESULT = 8;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Criteria c1 = s.createCriteria(Category.class);
        List<Category> categoryList = c1.list();

        Criteria c2 = s.createCriteria(Subcategory.class);
        List<Subcategory> subcategoryList = c2.list();

        Criteria c3 = s.createCriteria(Material.class);
        List<Material> materialList = c3.list();

        Criteria c4 = s.createCriteria(Size.class);
        List<Size> sizeList = c4.list();

        Status status = (Status) s.get(Status.class, 2);
        Criteria c5 = s.createCriteria(Product.class);       
        c5.addOrder(Order.desc("id"));
        
        c5.add(Restrictions.eq("status", status));
        responseObject.addProperty("allProductCount", c5.list().size());
        
        c5.setFirstResult(0);
        c5.setMaxResults(LoadData.MAX_RESULT);

        List<Product> productList = c5.list();
        for (Product product : productList) {
            product.setUser(null);
        }

        responseObject.add("categoryList", gson.toJsonTree(categoryList));
        responseObject.add("subcategoryList", gson.toJsonTree(subcategoryList));
        responseObject.add("materialList", gson.toJsonTree(materialList));
        responseObject.add("sizeList", gson.toJsonTree(sizeList));
        
        responseObject.add("productList", gson.toJsonTree(productList));
        responseObject.addProperty("status", true);
        System.out.println(gson.toJson(responseObject));

        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();
    }

}
