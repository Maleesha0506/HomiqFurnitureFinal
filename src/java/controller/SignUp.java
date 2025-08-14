package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.User;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = user.get("firstName").getAsString();
        String lastName = user.get("lastName").getAsString();
        final String email = user.get("email").getAsString();
        String mobile = user.get("mobile").getAsString();
        String password = user.get("password").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
    
        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "Please Enter Your First Name.");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Please Enter Your Last Name.");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message", "Please Enter Your Email.");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please Enter a Valid Email.");
        }else if(mobile.isEmpty()){
            responseObject.addProperty("message", "Please Enter Your Mobile.");
        }else if(!Util.isMobileValid(mobile)){
            responseObject.addProperty("message", "Please Enter a Valid Mobile.");
        }else if(password.isEmpty()){
            responseObject.addProperty("message", "Please Enter Your Password.");
        }else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("message", "Password must have at least 8 characters, "
                    + "including uppercase, lowercase, a number, and a special symbol.");
        } else {
         
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            
            Criteria criteria = s.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "This Email already Exists.");
            } else {
                User c = new User();
                c.setFirst_name(firstName);
                c.setLast_name(lastName);
                c.setEmail(email);
                c.setMobile(mobile);
                c.setPassword(password);

                final String verificationCode = Util.generateCode();
                c.setVerification(verificationCode);

                c.setCreated_at(new Date());

                s.save(c);
                s.beginTransaction().commit();

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Mail.sendMail(email, "HomiqFurniture - Verification", "<h1>" + verificationCode + "</h1>");
                    }
                }).start();

                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Thanks for joining Homiq. Please check your inbox to confirm your email.");
            }
            s.close();
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }
}
