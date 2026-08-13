<%@page contentType="text/html" pageEncoding="UTF-8" import="ServerErrors.*, java.sql.*, MyModules.Security"%>
<!DOCTYPE html>
<%/*
    session.setAttribute("ss_user","rain");
    session.setAttribute("ss_role",true);
    session.setAttribute("captcha",true);
    Security.setSecurity("bigPapaKetchuper");
    */// debug
    String ss_user = (String)session.getAttribute("ss_user");
    Boolean ss_role = (Boolean)session.getAttribute("ss_role");
    Boolean captcha = (Boolean)session.getAttribute("captcha");
    if (ss_user == null) throw new SessionError();
    if (captcha == null || captcha == false) throw new CaptchaError();
    Security sec = (Security) pageContext.getServletContext().getAttribute("security");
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
        <title>Active Learning - Accounts</title>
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
            <a href="Enrollment" class="nav-item nav-blue">Enrollment</a>
            <a href="Courses" class="nav-item nav-orange">Courses</a>
            <a href="Success" class="nav-item nav-green active">Account</a>
            <a href="DoLogout" class="nav-item nav-red">Log-out</a>
        </nav>
                
        <main class="table-contain">
            <div class="user-welcome">
                <p>Hello, <strong><%= ss_user %></strong>! You are logged in as <strong><%= role_name %></strong>.</p>
            </div>
            <table class="LoginDB">
            <%if(!role){%>
                <thead>
                    <tr><td colspan="2"><form action="GeneratePDF" method="post">
                        <input type="hidden" name="database" value="db"/>
                        <input type="submit" value="(+) Generate Report" class="report-button">
                    </form></td></tr>
                    <th>Username</th>
                    <th>Role</th>
                </thead>
                <tbody>
                    <td><%=ss_user%></td>
                    <td><%=role_name%></td>
                </tbody>
            <%} else {%>
                <thead>
                    <tr>
                        <td colspan="5">
                            <div class="action-bar">
                                <form action="GeneratePDF" method="post">
                                    <input type="hidden" name="database" value="db"/>
                                    <input type="submit" value="(+) Generate Report" class="report-button">
                                </form>
                                <form action="Add" method="POST">
                                    <input type="hidden" name="database" value="db"/>
                                    <button type="submit" class="add-button">(+) Add User</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                    <tr>
                        <th>Email</th>
                        <th>Password</th>
                        <th>Role</th>
                        <th colspan="2">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% 
                        Connection conn = (Connection) getServletContext().getAttribute("dbConn"); 
                        Statement s = conn.createStatement();
                        ResultSet rs = s.executeQuery("SELECT * FROM USERS ORDER BY USERROLE");
                        while (rs.next()){ %>
                            <tr class="table-content">
                                <td><%=rs.getString("EMAIL")%></td>
                                <td><%=sec.decrypt(rs.getString("PASSWORD"))%></td>
                                <td><%=rs.getString("USERROLE")%></td>
                                <!-- Edit Button -->
                                <td>
                                <form action="Edit" method="POST" style="display:inline-block">
                                    <input type="hidden" name="database" value="db"/>
                                    <input type="hidden" name="db_user" value="<%=rs.getString("EMAIL")%>"/>
                                    <input type="hidden" name="db_pass" value="<%=rs.getString("PASSWORD")%>"/>
                                    <input type="hidden" name="db_role" value="<%=rs.getString("USERROLE")%>"/>
                                    <button type="submit" class="edit-button">Edit</button>
                                </form>
                                </td>
                                <!-- Delete Button -->
                                <%if (!rs.getString("EMAIL").equals(ss_user)) { %>
                                <td>
                                <form action="DoDelete" method="POST" style="display:inline-block">
                                    <input type="hidden" name="database" value="db"/>
                                    <input type="hidden" name="db_user" value="<%=rs.getString("EMAIL")%>"/>
                                    <input type="hidden" name="db_pass" value="<%=rs.getString("PASSWORD")%>"/>
                                    <button type="submit" class="delete-button" onclick="return confirm('Are you sure you want to delete?\nThis action cannot be undone.');">Delete</button>
                                </form>
                                </td>
                                <%}%>
                            </tr>
                    <%}%>
                </tbody>
            <%}%>
            </table>
        </main>
        
        <footer class="footer-bottom"> 
            <p><%=pageContext.getServletContext().getAttribute("date")%> | <%=pageContext.getServletContext().getInitParameter("mp")%></p>
        </footer>
    </body>
</html>



