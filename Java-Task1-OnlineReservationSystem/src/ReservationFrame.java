import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class ReservationFrame extends JFrame {
    private final JTextField nameField = new JTextField(18);
    private final JTextField trainNoField = new JTextField(18);
    private final JTextField trainNameField = new JTextField(18);
    private final JComboBox<String> classBox = new JComboBox<>(new String[]{"Sleeper", "3AC", "2AC", "1AC"});
    private final JTextField dateField = new JTextField(18);
    private final JTextField fromField = new JTextField(18);
    private final JTextField toField = new JTextField(18);

    private final JTextField pnrField = new JTextField(14);
    private final JTextArea details = new JTextArea(8, 30);
    private final JButton cancelBtn = new JButton("Confirm Cancellation");
    private String fetchedPnr = null;

    public ReservationFrame() {
        super("Online Reservation System");
        trainNameField.setEditable(false);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book Ticket", bookPanel());
        tabs.addTab("Cancel Ticket", cancelPanel());
        add(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel bookPanel() {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        p.add(new JLabel("Passenger name:"));
        p.add(nameField);
        p.add(new JLabel("Train number:"));
        p.add(trainNoField);
        p.add(new JLabel("Train name (auto):"));
        p.add(trainNameField);
        p.add(new JLabel("Class type:"));
        p.add(classBox);
        p.add(new JLabel("Date (DD-MM-YYYY):"));
        p.add(dateField);
        p.add(new JLabel("From station:"));
        p.add(fromField);
        p.add(new JLabel("To station:"));
        p.add(toField);
        JButton book = new JButton("Book Ticket");
        book.addActionListener(e -> book());
        p.add(new JLabel());
        p.add(book);

        trainNoField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateTrain(); }
            public void removeUpdate(DocumentEvent e) { updateTrain(); }
            public void changedUpdate(DocumentEvent e) { updateTrain(); }
        });
        return p;
    }

    private JPanel cancelPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("PNR number:"));
        top.add(pnrField);
        JButton fetch = new JButton("Fetch");
        fetch.addActionListener(e -> fetch());
        top.add(fetch);
        p.add(top, BorderLayout.NORTH);
        details.setEditable(false);
        p.add(new JScrollPane(details), BorderLayout.CENTER);
        cancelBtn.setEnabled(false);
        cancelBtn.addActionListener(e -> cancel());
        p.add(cancelBtn, BorderLayout.SOUTH);
        return p;
    }

    private void updateTrain() {
        try {
            String n = Database.getTrainName(trainNoField.getText().trim());
            trainNameField.setText(n == null ? "" : n);
        } catch (SQLException ex) {
            trainNameField.setText("");
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void book() {
        String name = nameField.getText().trim();
        String trainNo = trainNoField.getText().trim();
        String trainName = trainNameField.getText().trim();
        String cls = (String) classBox.getSelectedItem();
        String date = dateField.getText().trim();
        String from = fromField.getText().trim();
        String to = toField.getText().trim();

        if (name.isEmpty() || trainNo.isEmpty() || date.isEmpty() || from.isEmpty() || to.isEmpty()) {
            error("Please fill in all fields.");
            return;
        }
        if (!trainNo.matches("\\d+")) {
            error("Train number must be numeric.");
            return;
        }
        if (trainName.isEmpty()) {
            error("Train not found. Try 12711, 12759 or 12841.");
            return;
        }
        try {
            LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException ex) {
            error("Invalid date. Use DD-MM-YYYY, e.g. 25-12-2026.");
            return;
        }
        try {
            String pnr = Database.book(name, trainNo, trainName, cls, date, from, to);
            JOptionPane.showMessageDialog(this,
                "Booking confirmed!\n\nPNR: " + pnr + "\nPassenger: " + name
                + "\nTrain: " + trainNo + " - " + trainName + "\nClass: " + cls
                + "\nDate: " + date + "\nFrom: " + from + "  To: " + to,
                "Booking Confirmation", JOptionPane.INFORMATION_MESSAGE);
            nameField.setText(""); trainNoField.setText(""); dateField.setText("");
            fromField.setText(""); toField.setText("");
        } catch (SQLException ex) {
            error("Database error: " + ex.getMessage());
        }
    }

    private void fetch() {
        String pnr = pnrField.getText().trim();
        if (pnr.isEmpty()) { error("Enter a PNR number."); return; }
        try {
            String[] r = Database.find(pnr);
            if (r == null) {
                details.setText("No booking found for " + pnr);
                cancelBtn.setEnabled(false);
                fetchedPnr = null;
                return;
            }
            details.setText("PNR: " + r[0] + "\nPassenger: " + r[1] + "\nTrain: " + r[2] + " - " + r[3]
                + "\nClass: " + r[4] + "\nDate: " + r[5] + "\nFrom: " + r[6] + "  To: " + r[7]);
            fetchedPnr = r[0];
            cancelBtn.setEnabled(true);
        } catch (SQLException ex) {
            error("Database error: " + ex.getMessage());
        }
    }

    private void cancel() {
        if (fetchedPnr == null) return;
        int ans = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this ticket?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            if (Database.cancel(fetchedPnr)) {
                JOptionPane.showMessageDialog(this, "Ticket " + fetchedPnr + " cancelled.");
                details.setText("");
                pnrField.setText("");
                cancelBtn.setEnabled(false);
                fetchedPnr = null;
            }
        } catch (SQLException ex) {
            error("Database error: " + ex.getMessage());
        }
    }
}

