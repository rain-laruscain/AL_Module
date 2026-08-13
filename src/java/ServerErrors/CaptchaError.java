package ServerErrors;
public class CaptchaError extends RuntimeException {
    public CaptchaError() {
        super("CAPTCHA Verification Failed");
    } 
}