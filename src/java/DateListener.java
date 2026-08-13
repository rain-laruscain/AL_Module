import javax.servlet.*;
import java.util.*;

public class DateListener implements ServletContextListener{
    @Override
    public void contextInitialized(ServletContextEvent sce){
        ServletContext context = sce.getServletContext();
        context.setAttribute("date",new Date());
    }
    @Override
    public void contextDestroyed(ServletContextEvent sce){
        
    }
}
