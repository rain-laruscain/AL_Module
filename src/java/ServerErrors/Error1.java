package ServerErrors;
public class Error1 extends RuntimeException {
    public Error1() {
        super("Username not found in database, password is blank.");
    } 
}