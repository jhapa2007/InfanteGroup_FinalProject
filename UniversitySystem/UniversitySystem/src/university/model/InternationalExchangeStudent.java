package university.model;

import university.capability.DiscountEligible;
import university.common.Course;
import university.common.Validate;
import university.common.VisaStatus;
import university.exception.EnrollmentException;
import university.exception.ValidationException;

// exchange: flat fees, needs an ACTIVE visa
public class InternationalExchangeStudent extends Enrollee implements DiscountEligible {
    public static final double ADMIN_FEE = 5000.0;
    public static final double FOREIGN_STUDENT_SURCHARGE = 7500.0;

    private String homeUniversity;
    private VisaStatus visaStatus;
    private double mouDiscountRate;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, VisaStatus visaStatus) {
        super(id, fullName);
        setHomeUniversity(homeUniversity);
        setVisaStatus(visaStatus);
    }

    // lets the menu pass the visa as text like "active"
    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatusText) {
        this(id, fullName, homeUniversity, VisaStatus.fromText(visaStatusText));
    }

    public String getHomeUniversity() {
        return homeUniversity;
    }

    public final void setHomeUniversity(String homeUniversity) {
        this.homeUniversity = Validate.requireText(homeUniversity, "Home university");
    }

    public VisaStatus getVisaStatus() {
        return visaStatus;
    }

    public final void setVisaStatus(VisaStatus visaStatus) {
        if (visaStatus == null) {
            throw new ValidationException("Visa status must not be empty.");
        }
        this.visaStatus = visaStatus;
    }

    public boolean hasActiveVisa() {
        return visaStatus == VisaStatus.ACTIVE;
    }

    @Override
    public void applyDiscountRate(double rate) {
        this.mouDiscountRate = BillingRules.requireRate(rate);
        markBillingChanged();
    }

    @Override
    public double getDiscountRate() {
        return mouDiscountRate;
    }

    // no enrolling with an expired visa
    @Override
    protected void checkEnrollmentAllowed(Course course) {
        if (!hasActiveVisa()) {
            throw new EnrollmentException("Cannot enroll " + getFullName() + ": visa is not ACTIVE.");
        }
    }

    @Override
    protected double computeGrossCharges() {
        return ADMIN_FEE + FOREIGN_STUDENT_SURCHARGE;
    }

    // MOU discount only applies to the surcharge
    @Override
    protected double computeCredits(double gross) {
        return FOREIGN_STUDENT_SURCHARGE * mouDiscountRate;
    }

    @Override
    protected String getCreditLabel() {
        return "Partner MOU discount (" + BillingRules.percent(mouDiscountRate) + " of surcharge)";
    }

    // expired visa = no clearance even if paid
    @Override
    protected String getAdditionalHoldReason() {
        return hasActiveVisa() ? null : "visa status is " + visaStatus + ".";
    }

    @Override
    public String getRoleTag() {
        return "EXCHANGE";
    }

    @Override
    protected String getListingDetail() {
        return homeUniversity;
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Exchange Student " + getFullName() + " from " + homeUniversity + " (Visa: " + visaStatus + ")";
    }

    @Override
    protected String getClearedMessage() {
        return "Exchange student " + getFullName() + " cleared for departure/exams.";
    }

    @Override
    protected String getRecordTitle() {
        return "EXCHANGE RECORD";
    }

    @Override
    protected void appendProfileLines(StringBuilder sb) {
        sb.append("Home University: ").append(homeUniversity).append(" | Visa: ").append(visaStatus).append('\n');
    }
}
