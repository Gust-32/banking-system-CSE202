package bw.bank.model;

public interface InterestBearing {
    double getInterestRate();            // monthly rate, e.g. 0.05 = 5%
    double calculateMonthlyInterest();   // amount earned this month
}
