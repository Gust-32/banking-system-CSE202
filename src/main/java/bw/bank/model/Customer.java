package bw.bank.model;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private final String customerId;
    private final String firstName;
    private final String surname;
    private final String address;
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String customerId, String firstName, String surname, String address) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
    }

    public void addAccount(Account a) { accounts.add(a); }
    public List<Account> getAccounts() { return List.copyOf(accounts); }

    public String getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
}
