import MyModules.Security;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.*;
import java.sql.*;
import ServerErrors.*;

public class DoAdd extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // check if user has admin perms or has a session attribute in general
                HttpSession session = request.getSession(false);
                String ss_user = (String)session.getAttribute("ss_user");
                Boolean ss_role = (Boolean)session.getAttribute("ss_role");
                if (ss_user == null) throw new SessionError();
                if (!ss_role) response.sendError(401);
                Security sec = (Security) getServletContext().getAttribute("security");
            // end of checking session
            
            //  STEPHEN ADD: check type
            String type=request.getParameter("type");
            if(type==null)type="db";
            System.out.println(type);
            
            Connection conn=null;
            PreparedStatement ps=null;
            
            // Login Database
            if(type.equals("db")){
                //  DERBY
                String new_user = (String)request.getParameter("new_user").trim();
                String new_pass = (String)request.getParameter("new_pass").trim();
                new_pass = sec.encrypt(new_pass);                               
                String new_role = (String)request.getParameter("new_role");
                
                conn = (Connection) getServletContext().getAttribute("dbConn"); 
                
                ps=conn.prepareStatement("INSERT INTO USERS(EMAIL, PASSWORD, USERROLE) VALUES(?, ?, ?)");
                ps.setString(1,new_user);
                ps.setString(2,new_pass);
                ps.setString(3,new_role);
                ps.executeUpdate();    
                
                response.sendRedirect("Success");
            }
            
            // Courses Database
            else if(type.equals("pg")){
                //  POSTGRES
                String coursename=request.getParameter("course_name").trim();
                String startdate=request.getParameter("start_date");
                String enddate=request.getParameter("end_date");
                
                conn = (Connection) getServletContext().getAttribute("pgConn"); 
                
                ps=conn.prepareStatement("INSERT INTO COURSES(COURSE_NAME, COURSE_START_DATE, COURSE_END_DATE) VALUES(?, ?, ?)");
                ps.setString(1,coursename);
                ps.setDate(2,java.sql.Date.valueOf(startdate)); 
                ps.setDate(3,java.sql.Date.valueOf(enddate));
                ps.executeUpdate();    
                
                response.sendRedirect("Courses");
            }
            
            // Enrollment Database
            else if(type.equals("my")){
                //  MYSQL
                String user_email=request.getParameter("email").trim();
                String course_id=request.getParameter("course_id").trim();
                String enroll_date=request.getParameter("enroll_date");
                String grade=request.getParameter("grade");
                
                conn = (Connection) getServletContext().getAttribute("myConn"); 
                
                ps=conn.prepareStatement("INSERT INTO ENROLLMENT(EMAIL, COURSE_ID, ENROLL_DATE, GRADE) VALUES(?, ?, ?, ?)");
                ps.setString(1,user_email);
                ps.setString(2,course_id);
                ps.setDate(3,java.sql.Date.valueOf(enroll_date));
                if(grade!=null&&!grade.trim().isEmpty()){
                    ps.setDouble(4,Double.parseDouble(grade));
                }else ps.setNull(4,java.sql.Types.DOUBLE);
                
                ps.executeUpdate();
                
                response.sendRedirect("Enrollment");
            }
            
            System.out.println(ps);
            response.sendRedirect("Success");
        } catch (Exception sql_e){
            sql_e.printStackTrace();
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}



