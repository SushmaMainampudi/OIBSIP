import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            Database.init();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Could not start database: " + e.getMessage());
            return;
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}