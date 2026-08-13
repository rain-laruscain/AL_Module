<%@page contentType="text/html" pageEncoding="UTF-8" import="ServerErrors.*, java.sql.*, MyModules.Security"%>
<!DOCTYPE html>
<%/*
    session.setAttribute("ss_user","rain");
    session.setAttribute("ss_role",true);
    session.setAttribute("captcha",true);
    */// debug
    String ss_user = (String)session.getAttribute("ss_user");
    Boolean ss_role = (Boolean)session.getAttribute("ss_role");
    Boolean captcha = (Boolean)session.getAttribute("captcha");
    if (ss_user == null) throw new SessionError();
    if (captcha == null || captcha == false) throw new CaptchaError();
    boolean role = (ss_role != null && ss_role == true);
    String role_name = (role ? "ADMIN" : "GUEST");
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
        <title>Active Learning - Enrollment</title>
        <script src="https://www.google.com/recaptcha/api.js" asynch defer></script>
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
                
        <nav class="nav-bar">
            <a href="Enrollment" class="nav-item nav-blue active">Enrollment</a>
            <a href="Courses" class="nav-item nav-orange">Courses</a>
            <a href="Success" class="nav-item nav-green">Account</a>
            <a href="DoLogout" class="nav-item nav-red">Log-out</a>
        </nav>
                 
        <main class="table-contain">
            <div class="user-welcome">
                <p>Hello, <strong><%= ss_user %></strong>! You are logged in as <strong><%= role_name %></strong>.</p>
            </div>
            <table class="EnrollmentDB">
                <thead>
                    <tr><td colspan="7">
                            <div class="action-bar">
                                <form action="GeneratePDF" method="post" class="enrollment-form">
                                    <input type="hidden" name="database" value="my"/>
                                    <% if(role){ %>
                                        <div class="filter-group">
                                        <label>Report Type: </label>
                                        <select name="search" required>
                                            <option value="all">All Grades Report</option>
                                            <option value="student">Student Grades Report</option>
                                            <option value="course">Course Grades Report</option>
                                        </select>
                                    </div>
                                    <div class="filter-group">
                                        <label>Student Username: </label>
                                        <input type="text" name="student" placeholder="username">
                                    </div>
                                    <div class="filter-group">
                                        <label>Course ID: </label>
                                        <input type="number" name="course" value=1 min="1">
                                    </div>
                                    <% } %>
                                    <input type="submit" class="report-button" value="(+) Generate Report">
                                </form>
                                <% if(role){ %>
                                <form action="Add" method="POST" class="enrollment-add">
                                    <input type="hidden" name="database" value="my"/>
                                    <button type="submit" class="add-button">(+) Enroll User</button>
                                </form>
                                <% } %>
                            </div>
                    </td></tr>     
                    <tr>
                        <th>Course ID</th>
                        <th>Course Name</th>
                        <th>Email</th>
                        <th>Enroll Date</th>
                        <th>Grade</th>
                        <% if(role){ %><th colspan="2">Actions</th><% } %>
                    </tr>
                </thead>
                <tbody>
                    <% 
                        Connection myConn = (Connection) getServletContext().getAttribute("myConn"); 
                        Connection pgConn = (Connection) getServletContext().getAttribute("pgConn"); 
                        Statement s = myConn.createStatement();
                        Statement s2 = pgConn.createStatement();
                        ResultSet rs = s.executeQuery("SELECT * FROM ENROLLMENT");
                        ResultSet cs;
                        String course_name = "null";
                        while (rs.next()){ %>
                            <tr>
                                <td><%=rs.getString("COURSE_ID")%></td>
                                <%  cs = s2.executeQuery("SELECT * FROM COURSES WHERE COURSE_ID = "+rs.getString("COURSE_ID"));
                                    while (cs.next()){ // get course name 
                                    course_name = (cs.getString("COURSE_NAME") != null) ? cs.getString("COURSE_NAME") : "null" ;
                                %>
                                    <td><%=course_name%></td> 
                                <%}%>
                                <td><%=rs.getString("EMAIL")%></td>
                                <td><%=rs.getString("ENROLL_DATE")%></td>
                                <td><%=rs.getString("GRADE")%></td>
                                <% if(role){ %>
                                <!-- Edit Button -->
                                <td>
                                <form action="Edit" method="POST" style="display:inline-block">
                                    <input type="hidden" name="database" value="my"/>
                                    <input type="hidden" name="db_user_email" value="<%=rs.getString("EMAIL")%>"/>
                                    <input type="hidden" name="db_course_id"" value="<%=rs.getString("COURSE_ID")%>"/>
                                    <input type="hidden" name="db_enroll_date" value="<%=rs.getString("ENROLL_DATE")%>"/>
                                    <input type="hidden" name="db_grade" value="<%=rs.getString("GRADE")%>"/>
                                    <button type="submit" class="edit-button">Edit</button>
                                </form>
                                </td>
                                <!-- Delete Button -->
                                <td>
                                <form action="DoDelete" method="POST" style="display:inline-block">
                                    <input type="hidden" name="database" value="my"/>
                                    <input type="hidden" name="course_id" value="<%=rs.getString("COURSE_ID")%>"/>
                                    <input type="hidden" name="email" value="<%=rs.getString("EMAIL")%>"/>
                                    <button type="submit" class="delete-button" onclick="return confirm('Are you sure you want to delete?\nThis action cannot be undone.');">Delete</button>
                                </form>
                                </td>
                                <% } %>
                            </tr>
                        <%}%>
                </tbody>
            </table>
        </main>
       <footer class="footer-bottom">
            <p><%=getServletContext().getAttribute("date")%> | <%=getServletContext().getInitParameter("mp")%></p>
        </footer>
    </body>
</html>

