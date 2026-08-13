import MyModules.Security;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.*;
import java.sql.*;
import ServerErrors.*;

public class DoEdit extends HttpServlet {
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
            
            String type=request.getParameter("database");
            if(type==null)type="db";
            
            Connection conn=null;
            PreparedStatement ps=null;
            
            System.out.println(type);
            
            if(type.equals("db")){
                String old_user = (String)request.getParameter("old_user").trim();
                String old_pass = (String)request.getParameter("old_pass").trim();
                String old_role = (String)request.getParameter("old_role").trim();
                
                String new_user = (String)request.getParameter("new_user").trim();
                String new_pass = (String)request.getParameter("new_pass").trim();
                new_pass = sec.encrypt(new_pass);
                String new_role = (String)request.getParameter("new_role").trim();
                
                System.out.println(old_user+old_pass+old_role);
                System.out.println(new_user+new_pass+new_role);
                
                // update current session handler's info 
                // if old user being updated is themself
                if (old_user.equals(ss_user)) {
                    session.setAttribute("ss_user", new_user);
                    // update current session role if new role is guest
                    if (new_role.equals("GUEST")) session.setAttribute("ss_role", false);
                }

                conn = (Connection) getServletContext().getAttribute("dbConn");

                ps = conn.prepareStatement("UPDATE USERS SET EMAIL = ?, PASSWORD = ?, USERROLE = ? WHERE EMAIL = ? AND PASSWORD = ? AND USERROLE = ?");
                ps.setString(1, new_user);
                ps.setString(2, new_pass);
                ps.setString(3, new_role);
                ps.setString(4, old_user);
                ps.setString(5, old_pass);
                ps.setString(6, old_role);
                ps.executeUpdate();
                
                // update enrollmentDB with new user details
                conn = (Connection) getServletContext().getAttribute("myConn");
                ps = conn.prepareStatement("UPDATE ENROLLMENT SET EMAIL = ? WHERE EMAIL = ?");
                ps.setString(1, new_user);
                ps.setString(2, old_user);
                ps.executeUpdate();
                
                response.sendRedirect("Success");
            }
            
            else if(type.equals("pg")){
                // POSTGRES
                String old_courseid = request.getParameter("old_courseid");
                String new_coursename = request.getParameter("new_coursename").trim();
                String new_startdate = request.getParameter("new_startdate");
                String new_enddate = request.getParameter("new_enddate");

                conn = (Connection) getServletContext().getAttribute("pgConn");

                ps=conn.prepareStatement("UPDATE COURSES SET COURSE_NAME = ?, COURSE_START_DATE = ?, COURSE_END_DATE = ? WHERE COURSE_ID = ?");
                ps.setString(1,new_coursename);
                ps.setDate(2,java.sql.Date.valueOf(new_startdate));
                ps.setDate(3,java.sql.Date.valueOf(new_enddate));
                ps.setInt(4,Integer.parseInt(old_courseid));
                ps.executeUpdate();
                
                response.sendRedirect("Courses");
            }
            
            else if (type.equals("my")) {
                // MYSQL
                String old_user_email=request.getParameter("old_user_email");
                String old_course_id=request.getParameter("old_course_id");
                
                String new_user_email=request.getParameter("new_user_email");
                String new_course_id=request.getParameter("new_course_id");
                String new_date_enrolled=request.getParameter("new_date_enrolled");
                String new_grade=request.getParameter("new_grade");

                conn = (Connection) getServletContext().getAttribute("myConn");
                
                ps=conn.prepareStatement("UPDATE ENROLLMENT SET EMAIL = ?, COURSE_ID = ?, ENROLL_DATE = ?, GRADE = ? WHERE EMAIL = ? AND COURSE_ID = ?");;
                ps.setString(1, new_user_email);
                ps.setString(2, new_course_id);
                ps.setDate(3, java.sql.Date.valueOf(new_date_enrolled));
                
                if (new_grade!=null&&!new_grade.trim().isEmpty()){
                    ps.setDouble(4,Double.parseDouble(new_grade));
                }else ps.setNull(4,java.sql.Types.DOUBLE);
                
                ps.setString(5,old_user_email);
                ps.setString(6,old_course_id);
                System.out.println(ps.toString());
                ps.executeUpdate();
                
                response.sendRedirect("Enrollment");
            }
        } catch (Exception sql_e){
            sql_e.printStackTrace();
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}



