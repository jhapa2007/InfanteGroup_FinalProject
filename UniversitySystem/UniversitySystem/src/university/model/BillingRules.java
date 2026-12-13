package university.model;

import university.exception.BillingException;

final class BillingRules {
    private BillingRules() {
    }

    static double requireRate(double rate) {
        if (Double.isNaN(rate) || rate < 0.0 || rate > 1.0) {
            throw new BillingException("Rate must be between 0.0 and 1.0 (0.20 means 20%).");
        }
        return rate;
    }

    static double requireAmount(double amount, String field) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new BillingException(field + " must be zero or more.");
        }
        return amount;
    }

    static String percent(double rate) {
        return String.format("%.0f%%", rate * 100.0);
    }
}
