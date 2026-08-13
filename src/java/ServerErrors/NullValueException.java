package ServerErrors;
public class NullValueException extends RuntimeException {
    public NullValueException() {
        super("Required values are blank.");
    } 
}


