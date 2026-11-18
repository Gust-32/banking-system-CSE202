package bw.bank.model;

public class SavingsAccount extends Account implements InterestBearing {
    public SavingsAccount(Customer c, String branch, double open) {
        super(c, branch, open);
    }
    public SavingsAccount(Customer c, String branch, double balance, String accountNumber) {
        super(c, branch, balance, accountNumber);
    }

    @Override public double getInterestRate() { return 0.0005; }   // 0.05% monthly
    @Override public double calculateMonthlyInterest() { return getBalance() * getInterestRate(); }
    @Override public String getAccountType() { return "SAVINGS"; }
}
