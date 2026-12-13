package university.exception;

public class ValidationException extends UniversityException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
