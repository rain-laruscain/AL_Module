<%@page import="MyModules.Security"%>
<%@page contentType="text/html" pageEncoding="UTF-8" import="ServerErrors.*, java.sql.*"%>
<!DOCTYPE html>
<%
    String ss_user = (String)session.getAttribute("ss_user");
    Boolean ss_role = (Boolean)session.getAttribute("ss_role");
    if (ss_user == null) throw new SessionError();
    if (!ss_role) response.sendError(401);
    Security sec = (Security) pageContext.getServletContext().getAttribute("security");
    
    String type=request.getParameter("database");
    if(type==null)type="db";
%>

<script>
    window.onpageshow = function(event) {
        if (event.persisted) {
            window.location.reload();
        }
    };
</script>

<html>
    <head>
        <link rel="stylesheet" type="text/css" href="css/style.css">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;700;900&display=swap" rel="stylesheet">
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Active Learning - Edit</title>
    </head>
    <body>
        <header class="header-top">
            <div class="h-left">
                <img src="images/logo.webp" alt="Active Learning" class="logo">
            </div>
            <div class="h-center">
                <h1>LUMENS</h1> 
            </div>
            <div class="h-right">
                <p class="info">
                    <%= pageContext.getServletContext().getInitParameter("subject")%> | <%= pageContext.getServletContext().getInitParameter("section") + "<br>"%>
                    <%= pageContext.getServletContext().getInitParameter("dev1")%> | <%= pageContext.getServletContext().getInitParameter("dev2") + "<br>"%>
                    <%= pageContext.getServletContext().getInitParameter("dev3")%> | <%= pageContext.getServletContext().getInitParameter("dev4") + "<br>"%>
                </p>
            </div> 
        </header>
        
        <div class="color-bar"></div>
        
        <main class="login-contain add">
            <div class="form-wrap">
                <% if (type.equals("db")){%>
                    <h1 class="add-head">EDIT: User</h1>
                <%}else if(type.equals("pg")){%>
                    <h1 class="add-head">EDIT: Course</h1>
                <%}else if(type.equals("my")){%>
                    <h1 class="add-head">EDIT: Enrollment</h1>
                <%}%>
            
                <form id="add_form" action="DoEdit" method="POST" class="login-form">
                    <input type="hidden" name="database" value="<%=type%>">
                    <!-- Login Database -->
                    <% if (type.equals("db")){%>
                        <input type="hidden" name="old_user" 
                               value="<%=request.getParameter("db_user")%>"/>
                        <input type="hidden" name="old_pass" 
                               value="<%=request.getParameter("db_pass")%>"/>
                        <input type="hidden" name="old_role" 
                               value="<%=request.getParameter("db_role")%>"/>
                        <div class="input-chunk">
                            <label>Email:</label>
                            <input size="30" maxlength="30" name="new_user" type="text" value="<%=(String) request.getParameter("db_user")%>" required> 
                        </div>
                        <div class="input-chunk">
                            <label>Password:</label>
                            <input size="20" maxlength="20" name="new_pass" type="text" value="<%=sec.decrypt(request.getParameter("db_pass"))%>" required>
                        </div>
                        <div class="input-chunk">
                            <label>Role:</label>
                            <div class="radio-group">
                                <%String db_role=(String) request.getParameter("db_role");
                                if (db_role!=null&&db_role.equals("ADMIN")){%>
                                    <label class="radio-label">Admin <input name="new_role" type="radio" value="ADMIN" checked required></label> 
                                    <label class="radio-label">Guest <input name="new_role" type="radio" value="GUEST" required></label> 
                                <%}else{%>
                                    <label class="radio-label">Admin <input name="new_role" type="radio" value="ADMIN" required></label> 
                                    <label class="radio-label">Guest <input name="new_role" type="radio" value="GUEST" checked required></label> 
                                <%}%>
                            </div>
                        </div>
                        <input type="submit" value="Submit" class="submit" onclick="return confirm('Are you sure with your changes?\nNote: If you change your own role to GUEST, you won\'t be able to access the admin database.');">
                    <%}else if(type.equals("pg")){%>
                        <input type="hidden" name="old_courseid" value="<%=request.getParameter("db_courseid")%>"/>
                        <div class="input-chunk">
                            <label>Course Name:</label>
                            <input size="30" name="new_coursename" type="text" value="<%=request.getParameter("db_coursename")%>" required>
                        </div>
                        <div class="input-chunk">
                            <label>Start Date:</label>
                            <input name="new_startdate" type="date" value="<%=request.getParameter("db_startdate")%>" required>
                        </div>
                        <div class="input-chunk">
                            <label>End Date:</label>
                            <input name="new_enddate" type="date" value="<%=request.getParameter("db_enddate")%>" required>
                        </div>
                        <input type="submit" value="Submit" class="submit" onclick="return confirm('Are you sure with your changes?');">
                    <!-- Enrollment -->
                    <%}else if(type.equals("my")){%>
                        <input type="hidden" name="old_user_email" value="<%=request.getParameter("db_user_email")%>"/>
                        <input type="hidden" name="old_course_id" value="<%=request.getParameter("db_course_id")%>"/>
                        <input type="hidden" name="old_date_enrolled" value="<%=request.getParameter("db_enroll_date")%>"/>
                        <input type="hidden" name="old_grade" value="<%=request.getParameter("db_grade")%>"/>
                        <div class="input-chunk">
                            <label for="new_user_email">Email: </label>
                            <select name="new_user_email" id="email">
                            <!-- this will be an auto select -->
                            <% 
                                String check = "";
                                Connection conn = (Connection) getServletContext().getAttribute("dbConn"); 
                                Statement s = conn.createStatement();
                                ResultSet rs = s.executeQuery("SELECT EMAIL FROM USERS WHERE USERROLE = \'GUEST\'");
                                while (rs.next()){ 
                                check = (rs.getString("EMAIL").equals(request.getParameter("db_user_email"))) ? "selected" : "";
                            %>    
                                    <option value="<%=rs.getString("EMAIL")%>" <%=check%> ><%=rs.getString("EMAIL")%></option>
                                <%}%>
                            </select>
                        </div>
                        <div class="input-chunk">
                            <label for="new_course_id">Course: </label>
                            <select name="new_course_id" id="course_id">
                            <!-- this will be an auto select -->
                            <% 
                                check = "";
                                conn = (Connection) getServletContext().getAttribute("pgConn"); 
                                s = conn.createStatement();
                                rs = s.executeQuery("SELECT COURSE_ID, COURSE_NAME FROM COURSES");
                                while (rs.next()){ 
                                    check = (rs.getString("COURSE_ID").equals(request.getParameter("db_course_id"))) ? "selected" : "";
                                %>  
                                    <option value="<%=rs.getString("COURSE_ID")%>" <%=check%>><%=rs.getString("COURSE_NAME")%></option>
                                <%}%>
                            </select>
                        </div>
                        <div class="input-chunk">
                            <label>Date Enrolled:</label>
                            <input name="new_date_enrolled" type="date" value="<%=request.getParameter("db_enroll_date")%>" required>
                        </div>
                        <div class="input-chunk">
                            <label>Grade:</label>
                            <input size="10" name="new_grade" min="0" max="100" type="number" value="<%=request.getParameter("db_grade")%>">
                        </div>
                        <input type="submit" value="Submit" class="submit" onclick="return confirm('Are you sure with your changes?');">
                    <%}%>
                </form> 
                <%
                    String link = "db"; 
                    if (type.equals("db")) link = "Success";
                    else if (type.equals("my")) link = "Enrollment";
                    else if (type.equals("pg")) link = "Courses";
                %>
                <div>
                    <a class="back-button" href="<%=link%>">Back</a>
                </div>
            </div>
        </main>
        <footer class="footer-bottom">
            <p><%=pageContext.getServletContext().getAttribute("date")%> | <%=pageContext.getServletContext().getInitParameter("mp")%></p>
        </footer>
    </body>
</html>
