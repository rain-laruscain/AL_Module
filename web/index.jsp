<%@page contentType="text/html" pageEncoding="UTF-8" import="ServerErrors.*"%>
<!DOCTYPE html>
<%
  if (session != null){
      session.removeAttribute("ss_user");
      session.invalidate();
  }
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
        <title>Active Learning - Log-in</title>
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
        
        <div class="color-bar"></div>
            
        <main class="login-contain">
            <div class="login-left">
                <img src="images/background1.webp" alt="Illustration-1" class="illustration">
            </div>
            <div class="login-right">
                <h1 class="login-title">LOG-IN</h1>
                <div class="form-wrap">
                    <form action="Login" method="post" class="login-form">
                        <div class="input-chunk">
                            <label for="username">Username/E-mail:</label>
                            <input type="text" name="user" id="username" />
                        </div>
                        <div class="input-chunk">
                            <label for="password">Password:</label>
                            <input type="password" name="password" id="password" />
                        </div>
                        <div class="captcha-contain">
                            <div class="g-recaptcha" data-sitekey="6LdXwrksAAAAANbZVUG3BN6sPdhOzqZ0OVRlhRuW"></div>
                        </div>
                        <input type="submit" name="submit" value="Log-in" class="submit">
                    </form>
                </div>
        </main>
            
        <footer class="footer-bottom"> 
            <p><%=pageContext.getServletContext().getAttribute("date")%> | <%=pageContext.getServletContext().getInitParameter("mp")%></p>
        </footer>
    </body>
</html>



