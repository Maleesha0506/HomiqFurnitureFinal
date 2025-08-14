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


@WebServlet(name = "SearchProducts", urlPatterns = {"/SearchProducts"})
public class SearchProducts extends HttpServlet {

    private static final int MAX_RESULT = 8;
    private static final int ACTIVE_ID = 2;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject resposeObject = new JsonObject();
        resposeObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Criteria c1 = s.createCriteria(Product.class);

        if (requestJsonObject.has("categoryName")) {
            String categoryName = requestJsonObject.get("categoryName").getAsString();
            if (categoryName != null && !categoryName.isEmpty()) {
                Criteria c2 = s.createCriteria(Category.class);
                c2.add(Restrictions.eq("name", categoryName));
                Category category = (Category) c2.uniqueResult();

                if (category != null) {
                    Criteria c3 = s.createCriteria(Subcategory.class);
                    c3.add(Restrictions.eq("category", category));
                    List<Subcategory> subcategoryList = c3.list();
                    if (!subcategoryList.isEmpty()) {
                        c1.add(Restrictions.in("subcategory", subcategoryList));
                    } else {
                        c1.add(Restrictions.idEq(-1));
                    }
                } else {
                    c1.add(Restrictions.idEq(-1));
                }
            }
        }

        
        if (requestJsonObject.has("materialName")) {
            String materialName = requestJsonObject.get("materialName").getAsString();
            if(materialName != null && !materialName.isEmpty()){
                Criteria c5 = s.createCriteria(Material.class);
                c5.add(Restrictions.eq("name", materialName));
                Material material = (Material) c5.uniqueResult();

                if(material != null){
                    c1.add(Restrictions.eq("material", material));
                }else{
                    c1.add(Restrictions.idEq(-1));
                }
            }
        }

        
        if (requestJsonObject.has("sizeValue")) {
            String sizeValue = requestJsonObject.get("sizeValue").getAsString();

            Criteria c6 = s.createCriteria(Size.class);
            c6.add(Restrictions.eq("type", sizeValue));
            Size size = (Size) c6.uniqueResult();

            c1.add(Restrictions.eq("size", size));
        }

        
        if (requestJsonObject.has("priceStart") && requestJsonObject.has("priceEnd")) {
            double priceStart = requestJsonObject.get("priceStart").getAsDouble();
            double priceEnd = requestJsonObject.get("priceEnd").getAsDouble();

            c1.add(Restrictions.ge("price", priceStart));
            c1.add(Restrictions.le("price", priceEnd));
        }

        if (requestJsonObject.has("searchValue")) {
            String searchValue = requestJsonObject.get("searchValue").getAsString();
            if (searchValue != null && !searchValue.isEmpty()) {
                c1.add(Restrictions.ilike("title", "%" + searchValue + "%"));
            }
        }

        if (requestJsonObject.has("sortValue")) {
            String sortValue = requestJsonObject.get("sortValue").getAsString();
            if (sortValue.equals("Default Sorting")) {
                // No specific order
            } else if (sortValue.equals("Price")) {
                c1.addOrder(Order.asc("price"));
            } else if (sortValue.equals("Product Name")) {
                c1.addOrder(Order.asc("title"));
            }
        }

        Status status = (Status) s.get(Status.class, SearchProducts.ACTIVE_ID);
        c1.add(Restrictions.eq("status", status));

        resposeObject.addProperty("allProductCount", c1.list().size());

        c1.setMaxResults(SearchProducts.MAX_RESULT);

        if (requestJsonObject.has("firstResult")) {
            int firstResult = requestJsonObject.get("firstResult").getAsInt();
            c1.setFirstResult(firstResult);
        }

        List<Product> productList = c1.list();
        for (Product product : productList) {
            product.setUser(null);
        }
        s.close();

        resposeObject.add("productList", gson.toJsonTree(productList));
        resposeObject.addProperty("status", true);
        response.setContentType("application/json");
        String toJson = gson.toJson(resposeObject);
        response.getWriter().write(toJson);
    }

}
