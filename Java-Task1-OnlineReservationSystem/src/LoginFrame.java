import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);

    public LoginFrame() {
        super("Online Reservation System - Login");
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.add(new JLabel("Username:"));
        p.add(userField);
        p.add(new JLabel("Password:"));
        p.add(passField);
        JButton login = new JButton("Login");
        login.addActionListener(e -> doLogin());
        p.add(new JLabel());
        p.add(login);
        add(p);
        getRootPane().setDefaultButton(login);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String u = userField.getText().trim();
        String pw = new String(passField.getPassword());
        if (u.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            if (Database.login(u, pw)) {
                new ReservationFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Access denied: invalid credentials.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
