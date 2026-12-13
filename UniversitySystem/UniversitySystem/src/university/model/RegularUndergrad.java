package university.model;

import university.capability.DiscountEligible;
import university.common.FeeSchedule;
import university.common.Validate;

// undergrad: max 24 units, undergrad rates, percent scholarship
public class RegularUndergrad extends Enrollee implements DiscountEligible {
    public static final int MAX_UNITS = 24;

    private String program;
    private double discountRate;

    public RegularUndergrad(String id, String fullName, String program) {
        super(id, fullName);
        setProgram(program);
    }

    public String getProgram() {
        return program;
    }

    public final void setProgram(String program) {
        this.program = Validate.requireText(program, "Degree program");
    }

    @Override
    public void applyDiscountRate(double rate) {
        this.discountRate = BillingRules.requireRate(rate);
        markBillingChanged();
    }

    @Override
    public double getDiscountRate() {
        return discountRate;
    }

    @Override
    protected int getMaxUnits() {
        return MAX_UNITS;
    }

    @Override
    protected double computeGrossCharges() {
        return FeeSchedule.UNDERGRADUATE.computeGross(getTotalUnits());
    }

    @Override
    protected double computeCredits(double gross) {
        return gross * discountRate;
    }

    @Override
    protected String getCreditLabel() {
        return "Scholarship (" + BillingRules.percent(discountRate) + ")";
    }

    @Override
    public String getRoleTag() {
        return "UNDERGRAD";
    }

    @Override
    protected String getListingDetail() {
        return program;
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Undergrad " + getFullName() + " (" + getId() + ") registered under " + program;
    }

    @Override
    protected String getClearedMessage() {
        return getFullName() + " is CLEARED for exams.";
    }

    @Override
    protected String getRecordTitle() {
        return "OFFICIAL RECORD";
    }

    @Override
    protected void appendProfileLines(StringBuilder sb) {
        sb.append("Program: ").append(program).append('\n');
    }
}
