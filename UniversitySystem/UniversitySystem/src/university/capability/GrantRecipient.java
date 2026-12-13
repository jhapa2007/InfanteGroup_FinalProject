package university.capability;

// gets a flat grant in pesos
public interface GrantRecipient {
    void applyResearchGrant(double amount);

    double getResearchGrant();
}
