import MyModules.Security;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class DBListener implements ServletContextListener {
    Connection dbConn, myConn, pgConn;
    
    public Connection createConn (ServletContextEvent sce, String type) {
        ServletContext context = sce.getServletContext();
        type = type+".";
        try {
            Class.forName(context.getInitParameter(type+"jdbcClassName"));
            System.out.println(type+"jdbcClassName: " + context.getInitParameter(type+"jdbcClassName"));
            String username = context.getInitParameter(type+"dbUserName");
            String password = context.getInitParameter(type+"dbPassword");
            String url = context.getInitParameter(type+"jdbcDriverURL") + "://" + context.getInitParameter(type+"dbHostName") + ":" + context.getInitParameter(type+"dbPort") + "/" + context.getInitParameter(type+"databaseName");
            System.out.println(url);
            Connection conn = DriverManager.getConnection(url, username, password);
            return conn;
        } catch (SQLException sqle){
            System.out.println("SQLException error occured - " + sqle.getMessage()); 
        } catch (ClassNotFoundException nfe){
            System.out.println("ClassNotFoundException error occured - " + nfe.getMessage());
        }
        return null;
    }
    
    @Override
    public void contextInitialized(ServletContextEvent sce){
        ServletContext context = sce.getServletContext();
        dbConn = createConn(sce, "db");
        myConn = createConn(sce, "my");
        pgConn = createConn(sce, "pg");
        context.setAttribute("dbConn", dbConn);
        context.setAttribute("myConn", myConn);
        context.setAttribute("pgConn", pgConn);
        Security sec = new Security();
        sec.setSecurity("bigPapaKetchuper");
        context.setAttribute("security", sec);
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce){
        dbConn = (Connection) sce.getServletContext().getAttribute("dbConn");
        myConn = (Connection) sce.getServletContext().getAttribute("myConn");
        pgConn = (Connection) sce.getServletContext().getAttribute("pgConn");
        try {
            dbConn.close();
            myConn.close();
            pgConn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
    }
}