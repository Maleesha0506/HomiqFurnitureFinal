package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.Material;
import hibernate.HibernateUtil;
import hibernate.Subcategory;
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


@WebServlet(name = "LoadProdcutData", urlPatterns = {"/LoadProdcutData"})
public class LoadProdcutData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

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

        Gson gson = new Gson();

        responseObject.add("categoryList", gson.toJsonTree(categoryList));
        responseObject.add("subcategoryList", gson.toJsonTree(subcategoryList));
        responseObject.add("materialList", gson.toJsonTree(materialList));
        responseObject.add("sizeList", gson.toJsonTree(sizeList));
        responseObject.addProperty("status", true);
        
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();
    }

}
