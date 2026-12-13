package university.common;

import university.exception.ValidationException;

// one course, can't be changed after it's made
public final class Course {
    private final String code;
    private final int units;

    public Course(String code, int units) {
        this.code = Validate.requireText(code, "Course code").toUpperCase();
        if (units < 0) {
            throw new ValidationException("Units must be zero or more.");
        }
        this.units = units;
    }

    public String getCode() {
        return code;
    }

    public int getUnits() {
        return units;
    }

    // exact match only, so "IT2" won't match "IT202"
    public boolean hasCode(String otherCode) {
        return otherCode != null && code.equalsIgnoreCase(otherCode.trim());
    }

    @Override
    public String toString() {
        return units == 0 ? code + " [AUDIT]" : code + " (" + units + "u)";
    }
}
