package university.capability;

// gets a percent discount (0.20 = 20%)
public interface DiscountEligible {
    void applyDiscountRate(double rate);

    double getDiscountRate();
}
