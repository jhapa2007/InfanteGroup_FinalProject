package university.capability;

public interface StipendEarner {
    double getMonthlyStipend();

    void setMonthlyStipend(double amount);

    void raiseStipend(double rate);

    double getNetStipendPayout();
}
