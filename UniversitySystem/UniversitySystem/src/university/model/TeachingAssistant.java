package university.model;

import university.capability.StipendEarner;
import university.common.FeeSchedule;
import university.common.Money;
import university.common.Validate;

// TA: pays grad tuition, stipend is kept separate
public class TeachingAssistant extends Enrollee implements StipendEarner {
    public static final double DEFAULT_MONTHLY_STIPEND = 18000.0;

    private String assignedCourse;
    private double monthlyStipend = DEFAULT_MONTHLY_STIPEND;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName);
        setAssignedCourse(assignedCourse);
    }

    // constructor chaining for a custom stipend
    public TeachingAssistant(String id, String fullName, String assignedCourse, double monthlyStipend) {
        this(id, fullName, assignedCourse);
        this.monthlyStipend = BillingRules.requireAmount(monthlyStipend, "Monthly stipend");
    }

    public String getAssignedCourse() {
        return assignedCourse;
    }

    public final void setAssignedCourse(String assignedCourse) {
        this.assignedCourse = Validate.requireText(assignedCourse, "Assigned course");
    }

    @Override
    public double getMonthlyStipend() {
        return monthlyStipend;
    }

    @Override
    public final void setMonthlyStipend(double amount) {
        this.monthlyStipend = BillingRules.requireAmount(amount, "Monthly stipend");
        markBillingChanged();
    }

    @Override
    public void raiseStipend(double rate) {
        BillingRules.requireRate(rate);
        setMonthlyStipend(monthlyStipend + monthlyStipend * rate);
    }

    // what's left of the stipend after tuition
    @Override
    public double getNetStipendPayout() {
        return Math.max(0.0, monthlyStipend - computeGrossCharges());
    }

    @Override
    protected double computeGrossCharges() {
        return FeeSchedule.GRADUATE.computeGross(getTotalUnits());
    }

    // stipend covers the tuition (capped at the gross)
    @Override
    protected double computeCredits(double gross) {
        return monthlyStipend;
    }

    @Override
    protected String getCreditLabel() {
        return "Stipend offset";
    }

    @Override
    public String getRoleTag() {
        return "TA";
    }

    @Override
    protected String getListingDetail() {
        return "Assisting: " + assignedCourse;
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Teaching Assistant " + getFullName() + " assigned to assist " + assignedCourse;
    }

    @Override
    protected String getClearedMessage() {
        return "TA " + getFullName() + " cleared.";
    }

    @Override
    protected String getRecordTitle() {
        return "TA RECORD";
    }

    @Override
    protected void appendProfileLines(StringBuilder sb) {
        sb.append("Assisting: ").append(assignedCourse).append('\n');
    }

    @Override
    protected void appendExtraLines(StringBuilder sb) {
        sb.append("\nMonthly Stipend: ").append(Money.format(monthlyStipend))
          .append(" | Net Payroll Payout: ").append(Money.format(getNetStipendPayout()));
    }
}
