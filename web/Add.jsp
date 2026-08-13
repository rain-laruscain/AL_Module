<%@page contentType="text/html" pageEncoding="UTF-8" import="ServerErrors.*, java.sql.*"%>
<!DOCTYPE html>
<%
    String ss_user = (String)session.getAttribute("ss_user");
    Boolean ss_role = (Boolean)session.getAttribute("ss_role");
    if (ss_user == null) throw new SessionError();
    if (!ss_role) response.sendError(401);
    
    //  STEPHEN ADDED: type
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
        <title>Active Learning - Add</title>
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
                    <h1 class="add-head">ADD: User</h1>
                <%}else if(type.equals("pg")){%>
                    <h1 class="add-head">ADD: Course</h1>
                <%}else if(type.equals("my")){%>
                    <h1 class="add-head">ADD: Enrollment</h1>
                <%}%>
                
                <form id="add_form" action="DoAdd" method="POST" class="login-form">
                    <!-- Login Database -->
                    <% if (type.equals("db")){%>
                        <input type="hidden" name="type" value="db"/>
                        <div class="input-chunk">
                            <label>Email:</label>
                            <input size="30" maxlength="30" name="new_user" type="text" required> 
                        </div>
                        <div class="input-chunk">
                            <label>Password:</label>
                            <input size="30" maxlength="30" name="new_pass" type="text" required>
                        </div>
                        <div class="input-chunk">
                            <label>Role:</label>
                            <div class="radio-group">
                                <label class="radio-label"><input name="new_role" type="radio" value="ADMIN" required>Admin</label>
                                <label class="radio-label"><input name="new_role" type="radio" value="ADMIN" checked required>Guest</label>
                            </div>
                        </div>
                    <!-- Courses Database -->
                    <%}else if(type.equals("pg")){%>
                        <input type="hidden" name="type" value="pg"/>
                        <div class="input-chunk">
                            <label>Course Name:</label>
                            <input size="30" name="course_name" type="text" required>
                        </div>
                        <div class="input-chunk">
                            <label>Start Date:</label>
                            <input name="start_date" type="date" required>
                        </div>
                        <div class="input-chunk">
                            <label>End Date:</label>
                            <input name="end_date" type="date" required>
                        </div>
                    <!-- Enrollment Database -->
                    <%}else if(type.equals("my")){%>
                        <input type="hidden" name="type" value="my"/>
                        <div class="input-chunk">
                            <label for="email">Email: </label>
                            <select name="email" id="email">
                            <!-- this will be an auto select -->
                            <% 
                                Connection conn = (Connection) getServletContext().getAttribute("dbConn"); 
                                Statement s = conn.createStatement();
                                ResultSet rs = s.executeQuery("SELECT EMAIL FROM USERS WHERE USERROLE = \'GUEST\'");
                                while (rs.next()){ %>
                                    <option value="<%=rs.getString("EMAIL")%>"><%=rs.getString("EMAIL")%></option>
                                <%}%>
                            </select>
                        </div>
                        <div class="input-chunk">
                            <label for="course_id">Course: </label>
                            <select name="course_id" id="course_id">
                            <!-- this will be an auto select -->
                            <% 
                                conn = (Connection) getServletContext().getAttribute("pgConn"); 
                                s = conn.createStatement();
                                rs = s.executeQuery("SELECT COURSE_ID, COURSE_NAME FROM COURSES");
                                while (rs.next()){ %>
                                    <option value="<%=rs.getString("COURSE_ID")%>"><%=rs.getString("COURSE_NAME")%></option>
                                <%}%>
                            </select>
                        </div>
                        <div class="input-chunk">
                            <label>Date Enrolled: </label>
                            <input name="enroll_date" type="date" required> 
                        </div>
                        <div class="input-chunk">
                            <label>Grade: </label>
                            <input size="10" name="grade" min="0" max="100" type="number"> 
                        </div>
                    <%}%>
                    <input type="submit" value="Submit" class="submit">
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
            <p><%=getServletContext().getAttribute("date")%> | <%=getServletContext().getInitParameter("mp")%></p>
        </footer>
    </body>
</html>
