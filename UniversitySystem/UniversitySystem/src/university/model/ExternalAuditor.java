package university.model;

import university.capability.DiscountEligible;
import university.common.Course;
import university.common.Validate;

// auditor: no credit, flat fee per course, clearance = campus pass
public class ExternalAuditor extends Enrollee implements DiscountEligible {
    public static final double FEE_PER_AUDITED_COURSE = 2000.0;

    private String organization;
    private double partnerDiscountRate;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        setOrganization(organization);
    }

    public String getOrganization() {
        return organization;
    }

    public final void setOrganization(String organization) {
        this.organization = Validate.requireText(organization, "Organization");
    }

    @Override
    public void applyDiscountRate(double rate) {
        this.partnerDiscountRate = BillingRules.requireRate(rate);
        markBillingChanged();
    }

    @Override
    public double getDiscountRate() {
        return partnerDiscountRate;
    }

    // audit courses always get 0 units
    @Override
    protected Course createCourse(String courseCode, int units) {
        return new Course(courseCode, 0);
    }

    @Override
    protected double computeGrossCharges() {
        return getCourseCount() * FEE_PER_AUDITED_COURSE;
    }

    @Override
    protected double computeCredits(double gross) {
        return gross * partnerDiscountRate;
    }

    @Override
    protected String getCreditLabel() {
        return "Corporate partner discount (" + BillingRules.percent(partnerDiscountRate) + ")";
    }

    @Override
    public String getRoleTag() {
        return "AUDITOR";
    }

    @Override
    protected String getListingDetail() {
        return organization;
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] External Auditor " + getFullName() + " from " + organization;
    }

    @Override
    protected String describeHold(String reason) {
        return "Library/Campus pass SUSPENDED: " + reason;
    }

    @Override
    protected String getClearedMessage() {
        return "Library/Campus pass ACTIVE for " + getFullName() + ".";
    }

    @Override
    protected String getRecordTitle() {
        return "CERTIFICATE OF ATTENDANCE (NO CREDIT)";
    }

    @Override
    protected void appendProfileLines(StringBuilder sb) {
        sb.append("Organization: ").append(organization).append('\n');
    }
}
