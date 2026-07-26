import java.util.*;

/**
 * Banking Information System
 * A Core Java console-based application demonstrating OOP principles
 * (Encapsulation, Abstraction, Inheritance, Polymorphism) to simulate
 * core banking operations such as account creation, deposit, withdrawal,
 * balance enquiry, fund transfer, and transaction history.
 */

// ---------------- Custom Exception ----------------
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}

// ---------------- Transaction class ----------------
class Transaction {
    private String type;
    private double amount;
    private double balanceAfter;

    public Transaction(String type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    @Override
    public String toString() {
        return String.format("%-12s | Amount: %-10.2f | Balance After: %.2f", type, amount, balanceAfter);
    }
}

// ---------------- Abstract Account class (Abstraction) ----------------
abstract class Account {
    protected String accountNumber;
    protected String holderName;
    protected double balance;
    protected List<Transaction> transactionHistory;

    public Account(String accountNumber, String holderName, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = initialDeposit;
        this.transactionHistory = new ArrayList<>();
        transactionHistory.add(new Transaction("OPEN", initialDeposit, balance));
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        balance += amount;
        transactionHistory.add(new Transaction("DEPOSIT", amount, balance));
    }

    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount > balance) {
            throw new InsufficientBalanceException(
                "Insufficient balance in account " + accountNumber + ". Available: " + balance);
        }
        balance -= amount;
        transactionHistory.add(new Transaction("WITHDRAW", amount, balance));
    }

    public void printStatement() {
        System.out.println("\n--- Transaction History for " + accountNumber + " (" + holderName + ") ---");
        for (Transaction t : transactionHistory) {
            System.out.println(t);
        }
    }

    // Abstract method - different account types can define their own rules
    public abstract double getMinimumBalance();
}

// ---------------- Savings Account (Inheritance) ----------------
class SavingsAccount extends Account {
    private static final double MIN_BALANCE = 500.0;
    private static final double INTEREST_RATE = 0.04; // 4% annual

    public SavingsAccount(String accountNumber, String holderName, double initialDeposit) {
        super(accountNumber, holderName, initialDeposit);
    }

    @Override
    public double getMinimumBalance() {
        return MIN_BALANCE;
    }

    public void applyInterest() {
        double interest = balance * INTEREST_RATE;
        deposit(interest);
        System.out.println("Interest of " + String.format("%.2f", interest) + " applied to " + accountNumber);
    }
}

// ---------------- Current Account (Inheritance) ----------------
class CurrentAccount extends Account {
    private static final double MIN_BALANCE = 1000.0;
    private static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(String accountNumber, String holderName, double initialDeposit) {
        super(accountNumber, holderName, initialDeposit);
    }

    @Override
    public double getMinimumBalance() {
        return MIN_BALANCE;
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount > balance + OVERDRAFT_LIMIT) {
            throw new InsufficientBalanceException(
                "Withdrawal exceeds overdraft limit for account " + accountNumber);
        }
        balance -= amount;
        transactionHistory.add(new Transaction("WITHDRAW", amount, balance));
    }
}

// ---------------- Bank class (manages all accounts) ----------------
class Bank {
    private Map<String, Account> accounts;
    private int nextAccountNumber;

    public Bank() {
        accounts = new HashMap<>();
        nextAccountNumber = 1001;
    }

    public String openAccount(String holderName, double initialDeposit, String type) {
        String accNo = "AC" + nextAccountNumber++;
        Account account;
        if (type.equalsIgnoreCase("current")) {
            account = new CurrentAccount(accNo, holderName, initialDeposit);
        } else {
            account = new SavingsAccount(accNo, holderName, initialDeposit);
        }
        accounts.put(accNo, account);
        return accNo;
    }

    public Account getAccount(String accNo) {
        return accounts.get(accNo);
    }

    public boolean accountExists(String accNo) {
        return accounts.containsKey(accNo);
    }

    public void transferFunds(String fromAcc, String toAcc, double amount) throws InsufficientBalanceException {
        if (!accountExists(fromAcc) || !accountExists(toAcc)) {
            throw new IllegalArgumentException("One or both account numbers do not exist.");
        }
        Account from = accounts.get(fromAcc);
        Account to = accounts.get(toAcc);
        from.withdraw(amount);
        to.deposit(amount);
    }

    public void listAllAccounts() {
        System.out.println("\n--- All Accounts ---");
        for (Account acc : accounts.values()) {
            System.out.printf("%s | %-15s | Balance: %.2f%n",
                    acc.getAccountNumber(), acc.getHolderName(), acc.getBalance());
        }
    }
}

// ---------------- Main Application ----------------
public class BankingInformationSystem {
    private static Bank bank = new Bank();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("=====================================");
        System.out.println("   WELCOME TO BANKING INFORMATION SYSTEM");
        System.out.println("=====================================");

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> createAccount();
                case 2 -> depositMoney();
                case 3 -> withdrawMoney();
                case 4 -> checkBalance();
                case 5 -> transferFunds();
                case 6 -> printStatement();
                case 7 -> bank.listAllAccounts();
                case 8 -> {
                    System.out.println("Thank you for using Banking Information System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n----------- MAIN MENU -----------");
        System.out.println("1. Open New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Check Balance");
        System.out.println("5. Transfer Funds");
        System.out.println("6. Print Mini Statement");
        System.out.println("7. List All Accounts");
        System.out.println("8. Exit");
    }

    private static void createAccount() {
        System.out.print("Enter Account Holder Name: ");
        String name = sc.next() + (sc.hasNextLine() ? sc.nextLine() : "");
        double initial = readDouble("Enter Initial Deposit Amount: ");
        System.out.print("Enter Account Type (savings/current): ");
        String type = sc.next();

        if (initial < 0) {
            System.out.println("Initial deposit cannot be negative.");
            return;
        }

        String accNo = bank.openAccount(name.trim(), initial, type);
        System.out.println("Account created successfully! Your Account Number is: " + accNo);
    }

    private static void depositMoney() {
        String accNo = readAccountNumber();
        if (accNo == null) return;
        double amount = readDouble("Enter amount to deposit: ");
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        bank.getAccount(accNo).deposit(amount);
        System.out.println("Deposit successful. New Balance: " + bank.getAccount(accNo).getBalance());
    }

    private static void withdrawMoney() {
        String accNo = readAccountNumber();
        if (accNo == null) return;
        double amount = readDouble("Enter amount to withdraw: ");
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return;
        }
        try {
            bank.getAccount(accNo).withdraw(amount);
            System.out.println("Withdrawal successful. New Balance: " + bank.getAccount(accNo).getBalance());
        } catch (InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void checkBalance() {
        String accNo = readAccountNumber();
        if (accNo == null) return;
        System.out.println("Current Balance: " + bank.getAccount(accNo).getBalance());
    }

    private static void transferFunds() {
        System.out.print("Enter Source Account Number: ");
        String from = sc.next();
        System.out.print("Enter Destination Account Number: ");
        String to = sc.next();
        double amount = readDouble("Enter amount to transfer: ");

        if (!bank.accountExists(from) || !bank.accountExists(to)) {
            System.out.println("Invalid account number(s). Transfer aborted.");
            return;
        }
        try {
            bank.transferFunds(from, to, amount);
            System.out.println("Transfer successful!");
        } catch (InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void printStatement() {
        String accNo = readAccountNumber();
        if (accNo == null) return;
        bank.getAccount(accNo).printStatement();
    }

    private static String readAccountNumber() {
        System.out.print("Enter Account Number: ");
        String accNo = sc.next();
        if (!bank.accountExists(accNo)) {
            System.out.println("Account not found.");
            return null;
        }
        return accNo;
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            sc.next();
        }
        return sc.nextInt();
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextDouble()) {
            System.out.print("Please enter a valid amount: ");
            sc.next();
        }
        return sc.nextDouble();
    }
}
