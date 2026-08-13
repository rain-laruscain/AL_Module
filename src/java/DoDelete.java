import ServerErrors.SessionError;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.*;
import java.sql.SQLException;
import javax.servlet.http.HttpSession;

public class DoDelete extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException{
        try {
            // check if user has admin perms or has a session attribute in general
                HttpSession session = request.getSession(false);
                String ss_user = (String)session.getAttribute("ss_user");
                Boolean ss_role = (Boolean)session.getAttribute("ss_role");
                if (ss_user == null) throw new SessionError();
                if (!ss_role) response.sendError(401);
                String type=request.getParameter("database");
                if(type==null)type="db";
            
            Connection conn=null;
            PreparedStatement ps=null;
            
            if(type.equals("db")){
                String db_user = (String)request.getParameter("db_user");
                String db_pass = (String)request.getParameter("db_pass");
                conn = (Connection) getServletContext().getAttribute("dbConn");
                
                // update logindb
                Statement s = conn.createStatement();
                s.executeUpdate("DELETE FROM USERS WHERE EMAIL = \'"+db_user+"\' AND PASSWORD =\'"+db_pass+"\'");
                
                // update enrollmentdb
                conn = (Connection) getServletContext().getAttribute("myConn");
                s = conn.createStatement();
                s.executeUpdate("DELETE FROM ENROLLMENT WHERE EMAIL = \'"+db_user+"\'");
                
                response.sendRedirect("Success");
            }
            
            else if(type.equals("pg")){
                String course_id = (String)request.getParameter("course_id");
                
                // update courses
                conn = (Connection) getServletContext().getAttribute("pgConn");
                Statement s = conn.createStatement();
                s.executeUpdate("DELETE FROM COURSES WHERE COURSE_ID = "+course_id);
                
                // update enrollmentdb
                conn = (Connection) getServletContext().getAttribute("myConn");
                s = conn.createStatement();
                s.executeUpdate("DELETE FROM ENROLLMENT WHERE COURSE_ID = "+course_id);
                
                response.sendRedirect("Courses");
            }
            
            else if(type.equals("my")){
                String course_id = (String)request.getParameter("course_id");
                String email = (String)request.getParameter("email");
                
                // update enrollmentdb
                conn = (Connection) getServletContext().getAttribute("myConn");
                Statement s = conn.createStatement();
                s.executeUpdate("DELETE FROM ENROLLMENT WHERE COURSE_ID = \'"+course_id+"\' AND EMAIL = \'"+email+"\'");
                
                response.sendRedirect("Enrollment");
            }

        } catch (SQLException sqe) {
            sqe.printStackTrace();
        }
    }
    
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
