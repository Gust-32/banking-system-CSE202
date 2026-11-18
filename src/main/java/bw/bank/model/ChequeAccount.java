package bw.bank.model;

public class ChequeAccount extends Account implements Withdrawable {
    private final String employer;
    private final String employerAddress;

    public ChequeAccount(Customer c, String branch, double open,
                         String employer, String employerAddress) {
        super(c, branch, open);
        if (isBlank(employer) || isBlank(employerAddress))
            throw new IllegalArgumentException("Cheque account requires employer name and address");
        this.employer = employer;
        this.employerAddress = employerAddress;
    }
    public ChequeAccount(Customer c, String branch, double balance, String accountNumber,
                         String employer, String employerAddress) {
        super(c, branch, balance, accountNumber);
        this.employer = employer;
        this.employerAddress = employerAddress;
    }
    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    @Override public void withdraw(double amt) {
        if (amt <= 0 || amt > getBalance()) throw new IllegalArgumentException("Invalid amount");
        setBalance(getBalance() - amt);
    }
    @Override public String getAccountType() { return "CHEQUE"; }
    public String getEmployer() { return employer; }
    public String getEmployerAddress() { return employerAddress; }
}
