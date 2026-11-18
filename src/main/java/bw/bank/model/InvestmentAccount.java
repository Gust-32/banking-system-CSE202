package bw.bank.model;

public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {
    public InvestmentAccount(Customer c, String branch, double open) {
        super(c, branch, validate(open));
    }
    public InvestmentAccount(Customer c, String branch, double balance, String accountNumber) {
        super(c, branch, balance, accountNumber);
    }
    private static double validate(double open) {
        if (open < 500) throw new IllegalArgumentException("Minimum opening deposit is BWP500");
        return open;
    }

    @Override public void withdraw(double amt) {
        if (amt <= 0 || amt > getBalance()) throw new IllegalArgumentException("Invalid amount");
        setBalance(getBalance() - amt);
    }
    @Override public double getInterestRate() { return 0.05; }     // 5% monthly
    @Override public double calculateMonthlyInterest() { return getBalance() * getInterestRate(); }
    @Override public String getAccountType() { return "INVESTMENT"; }
}
