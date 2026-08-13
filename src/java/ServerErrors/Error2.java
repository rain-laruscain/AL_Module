package ServerErrors;
public class Error2 extends RuntimeException {
    public Error2() {
        super("Correct username, incorrect password.");
    } 
}
