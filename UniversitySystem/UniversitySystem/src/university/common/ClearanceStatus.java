package university.common;

public final class ClearanceStatus {
    private final boolean cleared;
    private final String message;

    public ClearanceStatus(boolean cleared, String message) {
        this.cleared = cleared;
        this.message = message;
    }

    public static ClearanceStatus granted(String message) {
        return new ClearanceStatus(true, message);
    }

    public static ClearanceStatus hold(String message) {
        return new ClearanceStatus(false, message);
    }

    public boolean isCleared() {
        return cleared;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return (cleared ? "[CLEARANCE] " : "[CLEARANCE] HOLD: ") + message;
    }
}
