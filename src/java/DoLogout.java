import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class DoLogout extends HttpServlet{
    
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{
        res.setContentType("text/html");
        try{
            HttpSession session = req.getSession();
            session.removeAttribute("ss_user");
            session.invalidate();
            res.sendRedirect("Index");
        }catch(Exception e){
        }
    }
}
