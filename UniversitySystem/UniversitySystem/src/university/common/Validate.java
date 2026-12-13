package university.common;

import university.exception.ValidationException;

public final class Validate {
    private Validate() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    public static double requireNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new ValidationException(fieldName + " must be a number of zero or more.");
        }
        return value;
    }
}
