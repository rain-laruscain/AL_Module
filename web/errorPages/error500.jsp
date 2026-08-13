<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <link rel="stylesheet" type="text/css" href="css/style.css">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;700;900&display=swap" rel="stylesheet">
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Active Learning - 500 Internal Server Error</title>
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
        
        <main class="error-contain">
            <div class="error-box">
                <img src="images/error-icon.webp" alt="Error Icon" class="error-icon">
                <h1>This page is not working</h1>
                <p>The server encountered an unexpected condition that prevented it from fulfilling the request.</p>
                <p class="err-code">HTTP_ERROR_500</p>
                <div class="error-actions">
                    <a href="Index" class="error-button">Back</a> 
                </div>
            </div>
        </main>
        
        <footer class="footer-bottom"> 
            <p><%=pageContext.getServletContext().getAttribute("date")%> | <%=pageContext.getServletContext().getInitParameter("mp")%></p>
        </footer>
    </body>
</html>