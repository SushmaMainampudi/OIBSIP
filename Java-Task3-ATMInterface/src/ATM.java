import java.util.Scanner;

public class ATM {
    private final Bank bank;
    private final Scanner sc = new Scanner(System.in);

    public ATM(Bank bank) { this.bank = bank; }

    public void start() {
        Account acc = null;
        for (int i = 1; i <= 3 && acc == null; i++) {
            System.out.print("User ID: ");
            String id = sc.nextLine().trim();
            System.out.print("PIN: ");
            String pin = sc.nextLine().trim();
            acc = bank.authenticate(id, pin);
            if (acc == null) System.out.println("Invalid credentials. Attempts left: " + (3 - i));
        }
        if (acc == null) {
            System.out.println("Access denied. Card blocked.");
            return;
        }
        menu(acc);
    }

    private void menu(Account acc) {
        while (true) {
            System.out.println("\n===== ATM MENU =====");
            System.out.println("1. Transaction History");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Transfer");
            System.out.println("5. Quit");
            System.out.print("Choose: ");
            switch (sc.nextLine().trim()) {
                case "1": history(acc); break;
                case "2": withdraw(acc); break;
                case "3": deposit(acc); break;
                case "4": transfer(acc); break;
                case "5": System.out.println("Thank you for using the ATM. Goodbye!"); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private double readAmount(String prompt) {
        System.out.print(prompt);
        try {
            double v = Double.parseDouble(sc.nextLine().trim());
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void history(Account acc) {
        if (acc.getHistory().isEmpty()) {
            System.out.println("No transactions in this session.");
            return;
        }
        acc.getHistory().forEach(System.out::println);
        System.out.printf("Current balance: %.2f%n", acc.getBalance());
    }

    private void withdraw(Account acc) {
        double amt = readAmount("Amount to withdraw: ");
        if (amt < 0) { System.out.println("Invalid amount."); return; }
        if (acc.withdraw(amt)) System.out.printf("Withdrawn %.2f. Balance: %.2f%n", amt, acc.getBalance());
        else System.out.println("Insufficient Funds.");
    }

    private void deposit(Account acc) {
        double amt = readAmount("Amount to deposit: ");
        if (amt < 0) { System.out.println("Invalid amount."); return; }
        acc.deposit(amt);
        System.out.printf("Deposited %.2f. Balance: %.2f%n", amt, acc.getBalance());
    }

    private void transfer(Account acc) {
        System.out.print("Recipient account ID: ");
        String id = sc.nextLine().trim();
        Account to = bank.find(id);
        if (to == null || to == acc) { System.out.println("Invalid recipient."); return; }
        double amt = readAmount("Amount to transfer: ");
        if (amt < 0) { System.out.println("Invalid amount."); return; }
        if (acc.transferTo(to, amt)) System.out.printf("Transferred %.2f to %s. Balance: %.2f%n", amt, id, acc.getBalance());
        else System.out.println("Insufficient Funds.");
    }
}
