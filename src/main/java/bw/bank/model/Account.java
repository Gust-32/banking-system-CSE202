package bw.bank.model;

public abstract class Account {
    private static int counter = 1000;
    private final String accountNumber;
    private double balance;
    private final String branch;
    private final Customer owner;

    // new account: owner is checked before a number is used up
    protected Account(Customer owner, String branch, double openingDeposit) {
        this(requireOwner(owner), branch, openingDeposit, nextNumber());
    }

    // existing account loaded from the database
    protected Account(Customer owner, String branch, double balance, String accountNumber) {
        this.owner = requireOwner(owner);
        this.branch = branch;
        this.balance = balance;
        this.accountNumber = accountNumber;
    }

    private static Customer requireOwner(Customer owner) {
        if (owner == null) throw new IllegalArgumentException("An account must belong to a customer");
        return owner;
    }
    private static String nextNumber() { return "ACC" + (++counter); }

    // called at startup so new numbers continue after the highest saved one
    public static void syncCounter(int highest) {
        if (highest > counter) counter = highest;
    }

    public void deposit(double amt) {
        if (amt <= 0) throw new IllegalArgumentException("Amount must be positive");
        balance += amt;
    }
    public void deposit(double amt, String reference) { deposit(amt); }   // overloading

    protected void setBalance(double newBalance) {
        if (newBalance < 0) throw new IllegalArgumentException("Balance cannot be negative");
        balance = newBalance;
    }

    public abstract String getAccountType();

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public Customer getOwner() { return owner; }
    public String getBranch() { return branch; }
}
