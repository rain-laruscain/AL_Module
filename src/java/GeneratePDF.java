import MyModules.Security;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.*;
import java.sql.*;
import java.sql.SQLException;
import ServerErrors.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

public class GeneratePDF extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // check if user has admin perms or has a session attribute in general
            HttpSession session = request.getSession(false);
            String ss_user = (String)session.getAttribute("ss_user");
            Boolean ss_role = (Boolean)session.getAttribute("ss_role"); // 1 - admin ; 0 - guest
            if (ss_user == null) throw new SessionError();
            Security sec = (Security)(getServletContext().getAttribute("security"));
        // end of checking session 
        
        LocalDateTime now = LocalDateTime.now();
        String file_timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        String type=request.getParameter("database");
        if(type==null)type="db";
        
        String filename = ((type.equals("db")) ? "USERLIST_" : ((type.equals("pg")) ? "COURSELIST_" : "GRADES_") ) + (file_timestamp)+".pdf";

        
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\""+filename+"\"");
        
        try {       
            Connection conn;
            Statement s;
            ResultSet rs;
            ArrayDeque<String[]> dbTable = new ArrayDeque<>();
                    
            String header = (String)request.getServletContext().getInitParameter("reportHeader");
            String footer = (String)request.getServletContext().getInitParameter("reportFooter");
            
            switch(type){  
                case "db":
                    conn = (Connection) getServletContext().getAttribute("dbConn");
                    s = conn.createStatement(); 
                    rs = s.executeQuery("SELECT * FROM USERS ORDER BY USERROLE");
                    ReportPDF pdf_file;

                    while(rs.next()){
                        String user = rs.getString("EMAIL");
                        String pass = sec.decrypt(rs.getString("PASSWORD"));
                        String role = rs.getString("USERROLE");
                        System.out.println("Row: "+user+pass+role);
                        String[] row = {user,pass,role};
                        if (ss_role) {
                            dbTable.add(row); 
                            System.out.println("added "+row);
                        } else if (ss_user.equals(user)){
                            dbTable.add(row);
                            break;
                        }
                    }
                    pdf_file = new ReportPDF(response.getOutputStream(), type, dbTable, ss_user, ss_role,"","", "", "", header, footer); 
                    break;
                    
                case "pg":
                    conn = (Connection) getServletContext().getAttribute("pgConn");
                    s = conn.createStatement(); 
                    String rstart = (String)request.getParameter("start");
                    String rend = (String)request.getParameter("end");
                    rs = s.executeQuery("SELECT * FROM COURSES WHERE COURSE_START_DATE >= '"+rstart+"' AND COURSE_END_DATE <= '"+rend+"'");
                    String querystr = ("SELECT * FROM COURSES WHERE COURSE_START_DATE >= '"+rstart+"' AND COURSE_END_DATE <= '"+rend+"'");
                    System.out.print(querystr);

                    while(rs.next()){
                        String name = rs.getString("COURSE_NAME");
                        String start = rs.getString("COURSE_START_DATE");
                        String end = rs.getString("COURSE_END_DATE");
                        String[] row = {name,start,end};
                        dbTable.add(row);           
                    }
                    pdf_file = new ReportPDF(response.getOutputStream(), type, dbTable, ss_user, ss_role, rstart, rend, "", "", header, footer); 
                    break;
                    
                case "my":
                    Connection myConn = (Connection) getServletContext().getAttribute("myConn"); 
                    Connection pgConn = (Connection) getServletContext().getAttribute("pgConn"); 
                    s = myConn.createStatement();
                    Statement s2 = pgConn.createStatement();
                    String search = (String)request.getParameter("search");
                    String word = "";
                    if(ss_role){
                        if(search.equals("student")){
                            word = (String) request.getParameter("student");
                            rs = s.executeQuery("SELECT * FROM ENROLLMENT WHERE EMAIL = '"+(String)request.getParameter("student")+"'");
                        }else if(search.equals("course")){
                            word = (String) request.getParameter("course");
                            rs = s.executeQuery("SELECT * FROM ENROLLMENT WHERE COURSE_ID = "+(String)request.getParameter("course"));
                        }else{
                            word = "Records";
                            rs = s.executeQuery("SELECT * FROM ENROLLMENT");
                        }
                    }else{
                        word = ss_user;
                        search = "Student";
                        rs = s.executeQuery("SELECT * FROM ENROLLMENT WHERE EMAIL = '"+ss_user+"'");
                    }
                    while(rs.next()){
                        ResultSet cs = s2.executeQuery("SELECT * FROM COURSES WHERE COURSE_ID = "+rs.getString("COURSE_ID"));

                        String course_name = "";
                        while (cs.next()){ // get course name 
                            course_name = (cs.getString("COURSE_NAME") != null) ? cs.getString("COURSE_NAME") : "null" ;
                        }
                        
                        String name = rs.getString("EMAIL");
                        String id = rs.getString("COURSE_ID");
                        String date = rs.getString("ENROLL_DATE");
                        String grade = rs.getString("GRADE");
                        String[] row = {name,course_name,date,grade};
                        dbTable.add(row); 
                    }
                    pdf_file = new ReportPDF(response.getOutputStream(), type, dbTable, ss_user, ss_role,"","", search, word, header, footer); 
                    break;
            }
        } catch (SQLException sql_e){
            sql_e.printStackTrace();
        }
        
        response.sendRedirect("Success");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}

