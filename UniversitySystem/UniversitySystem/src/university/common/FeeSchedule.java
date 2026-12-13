package university.common;

// tuition rates in one place (grads and TAs share GRADUATE)
public enum FeeSchedule {
    UNDERGRADUATE(1500.0, 4500.0, "Miscellaneous fee"),
    GRADUATE(2800.0, 6000.0, "Lab and library fee");

    private final double ratePerUnit;
    private final double fixedFee;
    private final String fixedFeeLabel;

    FeeSchedule(double ratePerUnit, double fixedFee, String fixedFeeLabel) {
        this.ratePerUnit = ratePerUnit;
        this.fixedFee = fixedFee;
        this.fixedFeeLabel = fixedFeeLabel;
    }

    public double computeGross(int units) {
        return units * ratePerUnit + fixedFee;
    }

    public double getRatePerUnit() {
        return ratePerUnit;
    }

    public double getFixedFee() {
        return fixedFee;
    }

    public String getFixedFeeLabel() {
        return fixedFeeLabel;
    }
}
