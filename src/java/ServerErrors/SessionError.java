package ServerErrors;
public class SessionError extends RuntimeException {
    public SessionError() {
        super("User has not logged in yet to access the page.");
    } 
}