# Pula Trust Bank - Banking System (CSE202)

Object-oriented banking application written in Java for the CSE202 Object Oriented Analysis and Design with Java assignment (Part B).

**Student:** Augustine Seboko (cse25-244) | **Programme:** BSc Computer Systems Engineering, Year 2 Semester 1

## What it does
- Tellers register customers (each with a login) and open Savings, Investment and Cheque accounts.
- Customers log in and see only their own accounts, deposit, withdraw and view their transaction history.
- Interest is paid monthly: 5% on Investment accounts and 0.05% on Savings accounts.
- Rules from the brief: Savings allows no withdrawals, Investment needs BWP 500 to open, a Cheque account needs the employer's name and address, and an account cannot exist without a customer.

## Logins
| Role | Username | Password |
|---|---|---|
| Teller | `teller` | `teller123` |
| Sample customers | first name in lowercase, e.g. `kabo`, `neo`, `lesego` | `password1` |

The 10 sample customers (CUS1001 to CUS1010, each with one account) are added automatically the first time the application starts, and never twice.

## How to run
Requirements: Java 21 or newer and Apache Maven.

```
mvn compile
```

Then run `bw.bank.view.Launcher` (in VS Code, open `Launcher.java` and click **Run** above `main`). The JavaFX window needs a display, so on GitHub Codespaces use a desktop feature or run it on a local PC. The database file `bank.db` (SQLite) is created in the project folder on first run. Delete it to start again with fresh sample data.

## How to test
```
mvn test
```
`BankingIntegrationTest` runs a full flow through the controllers, model and database (register, log in, open accounts, deposit, withdraw, interest, reload, history). It uses its own file, `target/test-bank.db`, so the demo data is never changed. It needs no display.

## Project structure
```
src/main/java/bw/bank
  model/        Account (abstract), SavingsAccount, InvestmentAccount, ChequeAccount,
                Customer, Transaction, UserCredentials, InterestBearing, Withdrawable
  dao/          DatabaseConnection, CustomerDAO, AccountDAO, TransactionDAO, UserCredentialsDAO
  controller/   LoginController, CustomerController, AccountController, SampleDataLoader
  view/         MainApp, Launcher, LoginView, CustomerView, AccountView, Theme (JavaFX)
src/main/resources/bank.css      colours and styling for all screens
src/test/java/bw/bank            BankingIntegrationTest
```

## Design in brief
- **Layers:** views show information and collect input, controllers validate and coordinate, the model holds the rules, and the DAOs are the only classes that use SQL.
- **Abstraction and inheritance:** `Account` is abstract; the three account types extend it.
- **Interfaces:** `InterestBearing` (Savings, Investment) and `Withdrawable` (Investment, Cheque). Savings does not implement `Withdrawable`, so a withdrawal from it is impossible by design.
- **Polymorphism and overriding:** the controller treats accounts through these types; each class overrides `getAccountType()`, `getInterestRate()`, `calculateMonthlyInterest()` and `withdraw()`.
- **Overloading:** `Account.deposit(amount)` and `Account.deposit(amount, reference)`.
- **Encapsulation:** account attributes are private; the balance changes only through `deposit`, `withdraw` and the protected `setBalance`.
- **Persistence:** a balance change and its transaction record are saved in one database transaction. Passwords are stored as salted PBKDF2 hashes.
