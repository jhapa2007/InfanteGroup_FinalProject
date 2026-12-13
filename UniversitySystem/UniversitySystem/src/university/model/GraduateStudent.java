package university.model;

import university.capability.GrantRecipient;
import university.common.FeeSchedule;
import university.common.Money;
import university.common.Validate;

// grad: max 12 units, grad rates, flat research grant
public class GraduateStudent extends Enrollee implements GrantRecipient {
    public static final int MAX_UNITS = 12;

    private String thesisTopic;
    private double researchGrant;

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName);
        setThesisTopic(thesisTopic);
    }

    public String getThesisTopic() {
        return thesisTopic;
    }

    public final void setThesisTopic(String thesisTopic) {
        this.thesisTopic = Validate.requireText(thesisTopic, "Thesis topic");
    }

    @Override
    public void applyResearchGrant(double amount) {
        this.researchGrant = BillingRules.requireAmount(amount, "Research grant");
        markBillingChanged();
    }

    @Override
    public double getResearchGrant() {
        return researchGrant;
    }

    @Override
    protected int getMaxUnits() {
        return MAX_UNITS;
    }

    @Override
    protected double computeGrossCharges() {
        return FeeSchedule.GRADUATE.computeGross(getTotalUnits());
    }

    // ledger caps this at the gross so the balance never goes negative
    @Override
    protected double computeCredits(double gross) {
        return researchGrant;
    }

    @Override
    protected String getCreditLabel() {
        return "Research grant (" + Money.format(researchGrant) + " awarded)";
    }

    @Override
    public String getRoleTag() {
        return "GRAD";
    }

    @Override
    protected String getListingDetail() {
        return "Thesis: " + thesisTopic;
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Grad Student " + getFullName() + " (" + getId() + ") | Thesis: " + thesisTopic;
    }

    @Override
    protected String getClearedMessage() {
        return "Grad student " + getFullName() + " is CLEARED.";
    }

    @Override
    protected String getRecordTitle() {
        return "GRADUATE RECORD";
    }

    @Override
    protected void appendProfileLines(StringBuilder sb) {
        sb.append("Thesis: ").append(thesisTopic).append('\n');
    }
}
