import javax.swing.*;
import java.awt.*;

public class ATMGui extends JFrame {
    private final Bank bank;
    private Account current;
    private int attempts = 0;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final JTextField idField = new JTextField(12);
    private final JPasswordField pinField = new JPasswordField(12);
    private final JLabel loginMsg = new JLabel(" ");
    private final JLabel balanceLabel = new JLabel();
    private final JTextArea output = new JTextArea(10, 45);

    public ATMGui(Bank bank) {
        super("ATM Interface");
        this.bank = bank;
        root.add(loginPanel(), "login");
        root.add(menuPanel(), "menu");
        add(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel loginPanel() {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.add(new JLabel("User ID:"));
        p.add(idField);
        p.add(new JLabel("PIN:"));
        p.add(pinField);
        JButton login = new JButton("Login");
        login.addActionListener(e -> doLogin());
        p.add(login);
        p.add(loginMsg);
        return p;
    }

    private JPanel menuPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        balanceLabel.setFont(balanceLabel.getFont().deriveFont(Font.BOLD, 16f));
        p.add(balanceLabel, BorderLayout.NORTH);
        output.setEditable(false);
        p.add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 5, 6, 6));
        buttons.add(button("History", e -> showHistory()));
        buttons.add(button("Withdraw", e -> withdraw()));
        buttons.add(button("Deposit", e -> deposit()));
        buttons.add(button("Transfer", e -> transfer()));
        buttons.add(button("Quit", e -> {
            JOptionPane.showMessageDialog(this, "Thank you for using the ATM. Goodbye!");
            System.exit(0);
        }));
        p.add(buttons, BorderLayout.SOUTH);
        return p;
    }

    private JButton button(String text, java.awt.event.ActionListener l) {
        JButton b = new JButton(text);
        b.addActionListener(l);
        return b;
    }

    private void doLogin() {
        String id = idField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        Account a = bank.authenticate(id, pin);
        if (a != null) {
            current = a;
            attempts = 0;
            pinField.setText("");
            output.setText("");
            refresh();
            cards.show(root, "menu");
        } else {
            attempts++;
            if (attempts >= 3) {
                JOptionPane.showMessageDialog(this, "Access denied. Card blocked.");
                System.exit(0);
            }
            loginMsg.setText("Invalid. Attempts left: " + (3 - attempts));
        }
    }

    private void refresh() {
        balanceLabel.setText(String.format("Balance: %.2f", current.getBalance()));
    }

    private double readAmount(String msg) {
        String s = JOptionPane.showInputDialog(this, msg);
        if (s == null) return -1;
        try {
            double v = Double.parseDouble(s.trim());
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void showHistory() {
        if (current.getHistory().isEmpty()) {
            output.setText("No transactions in this session.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        current.getHistory().forEach(t -> sb.append(t).append("\n"));
        output.setText(sb.toString());
    }

    private void withdraw() {
        double amt = readAmount("Amount to withdraw:");
        if (amt < 0) { output.setText("Invalid amount."); return; }
        output.setText(current.withdraw(amt) ? "Withdrawn " + amt : "Insufficient Funds.");
        refresh();
    }

    private void deposit() {
        double amt = readAmount("Amount to deposit:");
        if (amt < 0) { output.setText("Invalid amount."); return; }
        current.deposit(amt);
        output.setText("Deposited " + amt);
        refresh();
    }

    private void transfer() {
        String id = JOptionPane.showInputDialog(this, "Recipient account ID:");
        if (id == null) return;
        Account to = bank.find(id.trim());
        if (to == null || to == current) { output.setText("Invalid recipient."); return; }
        double amt = readAmount("Amount to transfer:");
        if (amt < 0) { output.setText("Invalid amount."); return; }
        output.setText(current.transferTo(to, amt)
            ? "Transferred " + amt + " to " + id.trim() : "Insufficient Funds.");
        refresh();
    }
}
