package university.common;

import university.exception.BillingException;

// billing record, stored in centavos so the math is exact
public final class Ledger {
    // charges, credits and payments are kept separate
    private long grossCharges;
    private long credits;
    private long payments;
    private boolean assessed;
    private boolean current;

    // new charges, old payments stay
    public void setAssessment(double gross, double credit) {
        long grossC = Money.toCentavos(Validate.requireNonNegative(gross, "Gross charges"));
        long creditC = Money.toCentavos(Validate.requireNonNegative(credit, "Credit"));
        this.grossCharges = grossC;
        this.credits = Math.min(creditC, grossC);
        this.assessed = true;
        this.current = true;
    }

    // something changed, needs re-assessing
    public void markStale() {
        current = false;
    }

    // no zero/negative payments, no paying before assessing, no overpaying
    public void recordPayment(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new BillingException("Payment amount must be greater than zero.");
        }
        long amountC = Money.toCentavos(amount);
        if (amountC == 0) {
            throw new BillingException("Payment amount must be at least PHP 0.01.");
        }
        if (!assessed) {
            throw new BillingException("Fees have not been assessed yet; assess before paying.");
        }
        if (amountC > getBalanceCentavos()) {
            throw new BillingException("Payment of " + Money.formatCentavos(amountC)
                    + " exceeds the outstanding balance of " + Money.formatCentavos(getBalanceCentavos()) + ".");
        }
        payments += amountC;
    }

    public long getBalanceCentavos() {
        return grossCharges - credits - payments;
    }

    public double getBalance() {
        return Money.toPesos(getBalanceCentavos());
    }

    public double getGrossCharges() {
        return Money.toPesos(grossCharges);
    }

    public double getCredits() {
        return Money.toPesos(credits);
    }

    public double getPayments() {
        return Money.toPesos(payments);
    }

    public boolean isAssessed() {
        return assessed;
    }

    public boolean isCurrent() {
        return assessed && current;
    }
}
