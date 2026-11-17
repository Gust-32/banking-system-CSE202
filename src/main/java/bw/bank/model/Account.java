package bw.bank.model;

public abstract class Account {
    private static int counter = 1000;
    private final String accountNumber;
    protected double balance;
    private final String branch;
    private final Customer owner;

        protected Account(Customer owner, String branch, double openingDeposit) {
        this(owner, branch, openingDeposit, "ACC" + (++counter));
    }

    protected Account(Customer owner, String branch, double balance, String accountNumber) {
        this.owner = owner;
        this.branch = branch;
        this.balance = balance;
        this.accountNumber = accountNumber;
    }

    public static void syncCounter(int highest) {
        if (highest > counter) counter = highest;
    }

    public void deposit(double amt) {
        if (amt <= 0) throw new IllegalArgumentException("Amount must be positive");
        balance += amt;
    }
    public void deposit(double amt, String note) { deposit(amt); }

    public abstract void withdraw(double amt);
    public abstract String getAccountType();

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public Customer getOwner() { return owner; }
    public String getBranch() { return branch; }
}
    

