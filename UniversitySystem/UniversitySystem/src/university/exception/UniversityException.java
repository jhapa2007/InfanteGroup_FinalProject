package university.exception;

// parent of all our errors, the menu catches this one
public class UniversityException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public UniversityException(String message) {
        super(message);
    }
}
