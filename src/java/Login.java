import MyModules.Security;
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.sql.SQLException;
import ServerErrors.*;

public class Login extends HttpServlet{
    Connection conn;
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{        
        ServletConfig config = getServletConfig();
        ServletContext context = getServletContext();
        
        Security sec = new Security();
        String secretKey = config.getInitParameter("SecretKey");
        sec.setSecurity(secretKey);
        getServletContext().setAttribute("security", sec);
        
        res.setContentType("text/html");
        HttpSession session = req.getSession(true);
        boolean admin = false;
        String user = req.getParameter("user").trim();
        String pass = req.getParameter("password").trim();
        pass = sec.encrypt(pass);
        System.out.println(user);
        System.out.println(pass);
        
        check : try{
            String username = config.getInitParameter("dbUserName");
            String password = config.getInitParameter("dbPassword");
            String url = config.getInitParameter("jdbcDriverURL") + "://" + config.getInitParameter("dbHostName") + ":" + config.getInitParameter("dbPort") + "/" + config.getInitParameter("databaseName");
            conn = DriverManager.getConnection(url, username, password);
            System.out.println(conn==null);
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM USERS WHERE EMAIL = ? AND PASSWORD = ?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()){
                if (rs.getString("USERROLE").equals("ADMIN")) {admin = true;}
                session.setAttribute("ss_user",user);
                session.setAttribute("ss_role",admin);
                RequestDispatcher rd = req.getRequestDispatcher("CaptchaServlet");
                rd.forward(req, res);
                break check;
            } 
             
            // if both username and password is left blank, 
            // throw a NullValueException to call noLoginCredentials.jsp.
            if (pass.length() == 0 && user.length() == 0) throw new NullValueException();
            
            ps = conn.prepareStatement("SELECT * FROM USERS WHERE EMAIL = ?");
            ps.setString(1, user);
            rs = ps.executeQuery();
            if (rs.next()){
                // error_2.jsp (if the username is correct but incorrect password    
                if (!(rs.getString("PASSWORD").equals(pass))) throw new Error2();
            } else {
                // error_1.jsp (if the username is not in the DB, and password is blank)
                if (pass.length() == 0) throw new Error1();
                // error_3.jsp (if the username and password are both incorrect and both are not blank) 
                else throw new Error3();
            }
        } catch (NullValueException | Error1 | Error2 | Error3 e) {
            throw e; 
        } catch (SQLException e) {
            e.printStackTrace();
            res.sendError(500);
        } catch (Exception e) {
            throw new ServletException(e);
        } finally {
            try {
                if (conn != null) conn.close(); 
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    public void updateAlgorithm(){
        
    } 
}
