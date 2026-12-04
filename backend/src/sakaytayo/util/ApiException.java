package sakaytayo.util;

/** Thrown anywhere in the backend when a request breaks a rule. The web layer turns it into a JSON error. */
public class ApiException extends RuntimeException {
    private final int status;
    private final String code;

    public ApiException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int getStatus() { return status; }
    public String getCode() { return code; }
}
