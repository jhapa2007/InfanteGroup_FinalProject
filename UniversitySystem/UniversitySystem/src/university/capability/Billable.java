package university.capability;

public interface Billable {
    double assessFees();

    void processPayment(double amount);

    double getBalance();

    boolean isAssessmentCurrent();
}
