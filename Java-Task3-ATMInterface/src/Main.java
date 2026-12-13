import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        bank.addAccount(new Account("1001", "1234", 10000));
        bank.addAccount(new Account("1002", "5678", 5000));
        SwingUtilities.invokeLater(() -> new ATMGui(bank).setVisible(true));
    }
}