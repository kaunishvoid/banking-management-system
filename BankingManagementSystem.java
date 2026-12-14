import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** A small, in-memory console banking management system. */
public class BankingManagementSystem {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final Map<String, Account> ACCOUNTS = new LinkedHashMap<String, Account>();
    private static int nextAccountNumber = 1001;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("     SIMPLE BANKING SYSTEM");
        System.out.println("====================================");
        boolean running = true;
        while (running) {
            showMenu();
            String choice = readLine("Choose an option: ").trim();
            switch (choice) {
                case "1": createAccount(); break;
                case "2": viewBalance(); break;
                case "3": deposit(); break;
                case "4": withdraw(); break;
                case "5": transfer(); break;
                case "6": showStatement(); break;
                case "7": listAccounts(); break;
                case "0": running = false; break;
                default: System.out.println("Please choose a number from the menu.");
            }
            System.out.println();
        }
        System.out.println("Thank you for using the banking system.");
    }

    private static void showMenu() {
        System.out.println("1. Create account");
        System.out.println("2. Check balance");
        System.out.println("3. Deposit");
        System.out.println("4. Withdraw");
        System.out.println("5. Transfer");
        System.out.println("6. View account statement");
        System.out.println("7. List accounts");
        System.out.println("0. Exit");
    }

    private static void createAccount() {
        String name = readLine("Account holder name: ").trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        String number = String.valueOf(nextAccountNumber++);
        Account account = new Account(number, name);
        ACCOUNTS.put(number, account);
        System.out.println("Account created successfully.");
        System.out.println("Account number: " + number);
    }

    private static void viewBalance() {
        Account account = findAccount(readLine("Account number: ").trim());
        if (account != null) {
            System.out.println(account.getName() + "'s balance: " + money(account.getBalance()));
        }
    }

    private static void deposit() {
        Account account = findAccount(readLine("Account number: ").trim());
        if (account == null) return;
        BigDecimal amount = readAmount("Deposit amount: ");
        if (amount == null) return;
        account.deposit(amount, "Deposit");
        System.out.println("Deposit complete. New balance: " + money(account.getBalance()));
    }

    private static void withdraw() {
        Account account = findAccount(readLine("Account number: ").trim());
        if (account == null) return;
        BigDecimal amount = readAmount("Withdrawal amount: ");
        if (amount == null) return;
        if (!account.withdraw(amount, "Withdrawal")) {
            System.out.println("Insufficient funds.");
            return;
        }
        System.out.println("Withdrawal complete. New balance: " + money(account.getBalance()));
    }

    private static void transfer() {
        Account from = findAccount(readLine("From account number: ").trim());
        if (from == null) return;
        Account to = findAccount(readLine("To account number: ").trim());
        if (to == null) return;
        if (from == to) {
            System.out.println("Choose two different accounts.");
            return;
        }
        BigDecimal amount = readAmount("Transfer amount: ");
        if (amount == null) return;
        if (!from.withdraw(amount, "Transfer to " + to.getNumber())) {
            System.out.println("Insufficient funds.");
            return;
        }
        to.deposit(amount, "Transfer from " + from.getNumber());
        System.out.println("Transfer complete.");
        System.out.println("New balance for " + from.getNumber() + ": " + money(from.getBalance()));
    }

    private static void showStatement() {
        Account account = findAccount(readLine("Account number: ").trim());
        if (account == null) return;
        System.out.println("Statement for " + account.getName() + " (" + account.getNumber() + ")");
        if (account.getTransactions().isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (String transaction : account.getTransactions()) System.out.println(transaction);
        System.out.println("Current balance: " + money(account.getBalance()));
    }

    private static void listAccounts() {
        if (ACCOUNTS.isEmpty()) {
            System.out.println("No accounts have been created yet.");
            return;
        }
        System.out.println("Account number | Holder | Balance");
        for (Account account : ACCOUNTS.values()) {
            System.out.println(account.getNumber() + " | " + account.getName() + " | " + money(account.getBalance()));
        }
    }

    private static Account findAccount(String number) {
        Account account = ACCOUNTS.get(number);
        if (account == null) System.out.println("Account not found.");
        return account;
    }

    private static BigDecimal readAmount(String prompt) {
        String value = readLine(prompt).trim();
        try {
            BigDecimal amount = new BigDecimal(value).setScale(2, RoundingMode.UNNECESSARY);
            if (amount.signum() <= 0) {
                System.out.println("Amount must be greater than zero.");
                return null;
            }
            return amount;
        } catch (NumberFormatException | ArithmeticException ex) {
            System.out.println("Enter a valid amount with no more than two decimal places.");
            return null;
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine();
    }

    private static String money(BigDecimal amount) {
        return "$" + amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }

    private static final class Account {
        private final String number;
        private final String name;
        private BigDecimal balance = new BigDecimal("0.00");
        private final List<String> transactions = new ArrayList<String>();

        private Account(String number, String name) {
            this.number = number;
            this.name = name;
            record("Account opened", BigDecimal.ZERO);
        }

        private String getNumber() { return number; }
        private String getName() { return name; }
        private BigDecimal getBalance() { return balance; }
        private List<String> getTransactions() { return transactions; }

        private void deposit(BigDecimal amount, String description) {
            balance = balance.add(amount);
            record(description, amount);
        }

        private boolean withdraw(BigDecimal amount, String description) {
            if (balance.compareTo(amount) < 0) return false;
            balance = balance.subtract(amount);
            record(description, amount.negate());
            return true;
        }

        private void record(String description, BigDecimal change) {
            transactions.add(LocalDateTime.now().format(TIME_FORMAT) + " | " + description
                    + " | " + (change.signum() > 0 ? "+" : "") + money(change)
                    + " | Balance: " + money(balance));
        }
    }
}
