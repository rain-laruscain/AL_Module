import ServerErrors.CaptchaError;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.json.JSONObject;


public class CaptchaServlet extends HttpServlet {
    
    private static final String SECRET_KEY = "6LdXwrksAAAAAHqY4IOczDdC0Wk1iRgL_RCeQpp2";
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String gRecaptchaResponse = request.getParameter("g-recaptcha-response");
        
        if (gRecaptchaResponse == null || gRecaptchaResponse.isEmpty()){
            throw new CaptchaError();
        }
        
        boolean isValid = verifyCaptcha(gRecaptchaResponse);
        
        if (isValid){
            session.setAttribute("captcha", isValid);
            response.sendRedirect("Success");
        }
        else{
            throw new CaptchaError();
        }
    }
    
    private boolean verifyCaptcha(String gRecaptchaResponse) throws IOException {
        String url = "https://www.google.com/recaptcha/api/siteverify";
        String params = "secret=" + SECRET_KEY +"&response=" + gRecaptchaResponse;
        
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        try (OutputStream os = con.getOutputStream()) {
            os.write(params.getBytes());
        }
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder response = new StringBuilder();
        String inputLine;
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        JSONObject jsonResponse = new JSONObject(response.toString());
        return jsonResponse.getBoolean("success");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
