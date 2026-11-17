package bw.bank.model;

public class ChequeAccount extends Account {
    private final String employer;
    private final String employerAddress;

    public ChequeAccount(Customer c, String branch, double open,
                         String employer, String employerAddress) {
        super(c, branch, open);
        if (employer == null || employer.isBlank())
            throw new IllegalArgumentException("Cheque account requires employment details");
        this.employer = employer;
        this.employerAddress = employerAddress;
    }

        public ChequeAccount(Customer c, String branch, double balance, String accountNumber,
                         String employer, String employerAddress) {
        super(c, branch, balance, accountNumber);
        this.employer = employer;
        this.employerAddress = employerAddress;
    }

    @Override public void withdraw(double amt) {
        if (amt <= 0 || amt > balance) throw new IllegalArgumentException("Invalid amount");
        balance -= amt;
    }
    @Override public String getAccountType() { return "CHEQUE"; }
    public String getEmployer() { return employer; }
    public String getEmployerAddress() { return employerAddress; }
}