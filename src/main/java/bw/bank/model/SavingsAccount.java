package bw.bank.model;

public class SavingsAccount extends Account implements InterestBearing {
    public SavingsAccount(Customer c, String branch, double open) {
        super(c, branch, open);
    }

        public SavingsAccount(Customer c, String branch, double balance, String accountNumber) {
        super(c, branch, balance, accountNumber);
    }

    @Override public void withdraw(double amt) {
        throw new UnsupportedOperationException("Savings accounts do not allow withdrawals");
    }
    @Override public double getInterestRate() { return 0.0005; }
    @Override public void payInterest() { balance += balance * getInterestRate(); }
    @Override public String getAccountType() { return "SAVINGS"; }
}