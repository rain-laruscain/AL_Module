package ServerErrors;
public class Error3 extends RuntimeException {
    public Error3() {
        super("Incorrect username and password.");
    } 
}