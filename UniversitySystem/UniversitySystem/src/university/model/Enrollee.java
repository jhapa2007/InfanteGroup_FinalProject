package university.model;

import java.util.List;

import university.capability.Billable;
import university.capability.Clearable;
import university.capability.Enrollable;
import university.common.ClearanceStatus;
import university.common.Course;
import university.common.CourseLoad;
import university.common.Ledger;
import university.common.Money;
import university.exception.EnrollmentException;

// parent of all 5 types - shared enroll, billing and clearance code
public abstract class Enrollee extends UniversityMember implements Enrollable, Billable, Clearable {
    protected static final int NO_UNIT_LIMIT = Integer.MAX_VALUE;

    // has-a course list and has-a ledger
    private final CourseLoad courseLoad = new CourseLoad();
    private final Ledger ledger = new Ledger();
    private boolean cleared;

    protected Enrollee(String id, String fullName) {
        super(id, fullName);
    }

    // same steps for everyone, subclasses only change the hooks
    @Override
    public final void enrollCourse(String courseCode, int units) {
        Course course = createCourse(courseCode, units);
        checkEnrollmentAllowed(course);
        int max = getMaxUnits();
        if (max != NO_UNIT_LIMIT && courseLoad.getTotalUnits() + course.getUnits() > max) {
            throw new EnrollmentException("Max unit load (" + max + ") exceeded for " + getFullName()
                    + ". Current load: " + courseLoad.getTotalUnits() + "u.");
        }
        courseLoad.add(course);
        ledger.markStale();
    }

    // removes the course and subtracts its real units
    @Override
    public final Course dropCourse(String courseCode) {
        Course removed = courseLoad.remove(courseCode);
        ledger.markStale();
        return removed;
    }

    @Override
    public final List<Course> getCourses() {
        return courseLoad.asList();
    }

    @Override
    public final int getTotalUnits() {
        return courseLoad.getTotalUnits();
    }

    public final int getCourseCount() {
        return courseLoad.size();
    }

    // hook: normal courses need at least 1 unit
    protected Course createCourse(String courseCode, int units) {
        if (units < 1) {
            throw new EnrollmentException("Units must be at least 1.");
        }
        return new Course(courseCode, units);
    }

    // hook: extra rules (exchange uses this for the visa)
    protected void checkEnrollmentAllowed(Course course) {
    }

    // hook: unit cap, none by default
    protected int getMaxUnits() {
        return NO_UNIT_LIMIT;
    }

    // compute charges and credits, payments are kept
    @Override
    public final double assessFees() {
        double gross = computeGrossCharges();
        double credit = computeCredits(gross);
        ledger.setAssessment(gross, credit);
        return ledger.getBalance();
    }

    @Override
    public final void processPayment(double amount) {
        ledger.recordPayment(amount);
    }

    @Override
    public final double getBalance() {
        return ledger.getBalance();
    }

    @Override
    public final boolean isAssessmentCurrent() {
        return ledger.isCurrent();
    }

    public final double getGrossCharges() {
        return ledger.getGrossCharges();
    }

    public final double getCredits() {
        return ledger.getCredits();
    }

    public final double getTotalPaid() {
        return ledger.getPayments();
    }

    // call this when a discount/grant/stipend changes
    protected final void markBillingChanged() {
        ledger.markStale();
    }

    protected abstract double computeGrossCharges();

    protected double computeCredits(double gross) {
        return 0.0;
    }

    protected String getCreditLabel() {
        return "Credits";
    }

    // checks: assessed? up to date? paid? anything else?
    @Override
    public final ClearanceStatus evaluateClearance() {
        ClearanceStatus status;
        String extraHold = getAdditionalHoldReason();
        if (!ledger.isAssessed()) {
            status = ClearanceStatus.hold(describeHold("fees for " + getFullName() + " have not been assessed."));
        } else if (!ledger.isCurrent()) {
            status = ClearanceStatus.hold(describeHold("course load or billing terms changed since the last assessment; re-assess fees."));
        } else if (ledger.getBalanceCentavos() > 0) {
            status = ClearanceStatus.hold(describeHold(getFullName() + " still owes "
                    + Money.format(ledger.getBalance()) + "."));
        } else if (extraHold != null) {
            status = ClearanceStatus.hold(describeHold(extraHold));
        } else {
            status = ClearanceStatus.granted(getClearedMessage());
        }
        cleared = status.isCleared();
        return status;
    }

    @Override
    public final boolean isCleared() {
        return cleared;
    }

    protected String getAdditionalHoldReason() {
        return null;
    }

    protected String describeHold(String reason) {
        return reason;
    }

    protected abstract String getClearedMessage();

    // builds the record text, the controller prints it
    @Override
    public final String issueRecord() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(getRecordTitle()).append(": ")
          .append(getFullName()).append(" [").append(getId()).append("] ===\n");
        appendProfileLines(sb);
        sb.append("Courses: ").append(courseLoad).append(" | Units: ").append(getTotalUnits()).append('\n');
        if (ledger.isAssessed()) {
            sb.append("Gross Charges: ").append(Money.format(ledger.getGrossCharges()))
              .append(" | ").append(getCreditLabel()).append(": ").append(Money.format(ledger.getCredits()))
              .append(" | Paid: ").append(Money.format(ledger.getPayments())).append('\n');
            sb.append("Current Balance: ").append(Money.format(ledger.getBalance()));
            if (!ledger.isCurrent()) {
                sb.append(" (out of date: re-assess fees)");
            }
        } else {
            sb.append("Current Balance: not yet assessed");
        }
        appendExtraLines(sb);
        return sb.toString();
    }

    protected abstract String getRecordTitle();

    protected abstract void appendProfileLines(StringBuilder sb);

    protected void appendExtraLines(StringBuilder sb) {
    }
}
