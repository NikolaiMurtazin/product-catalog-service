package exception;

public class DatabaseDriverException extends RuntimeException {
    public DatabaseDriverException(String message, Throwable cause) {
        super(message, cause);
    }
}
