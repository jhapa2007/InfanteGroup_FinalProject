package university.model;

import university.capability.RecordIssuable;
import university.common.Validate;

// top parent class - stuff every person has
public abstract class UniversityMember implements RecordIssuable {
    private final String id;
    private String fullName;

    protected UniversityMember(String id, String fullName) {
        this.id = Validate.requireText(id, "ID");
        this.fullName = Validate.requireText(fullName, "Full name");
    }

    public final String getId() {
        return id;
    }

    public final String getFullName() {
        return fullName;
    }

    public final void setFullName(String fullName) {
        this.fullName = Validate.requireText(fullName, "Full name");
    }

    public abstract String getRoleTag();

    protected abstract String getListingDetail();

    public abstract String getRegistrationMessage();

    // the one-line listing for option 1
    public final String getSummaryLine() {
        return "[" + getRoleTag() + "] " + id + " - " + fullName + " (" + getListingDetail() + ")";
    }

    @Override
    public String toString() {
        return getSummaryLine();
    }
}
