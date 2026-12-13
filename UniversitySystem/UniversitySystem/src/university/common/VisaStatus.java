package university.common;

import university.exception.ValidationException;

// only ACTIVE or EXPIRED, no typos possible
public enum VisaStatus {
    ACTIVE,
    EXPIRED;

    public static VisaStatus fromText(String text) {
        String clean = Validate.requireText(text, "Visa status").toUpperCase();
        for (VisaStatus status : values()) {
            if (status.name().equals(clean)) {
                return status;
            }
        }
        throw new ValidationException("Visa status must be ACTIVE or EXPIRED.");
    }
}
