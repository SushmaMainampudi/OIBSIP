import java.sql.*;
import java.util.Random;

public class Database {
    private static final String URL = "jdbc:sqlite:reservation.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS users(username TEXT PRIMARY KEY, password TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS trains(train_no TEXT PRIMARY KEY, train_name TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS reservations(pnr TEXT PRIMARY KEY, passenger TEXT NOT NULL, "
                    + "train_no TEXT NOT NULL, train_name TEXT NOT NULL, class_type TEXT NOT NULL, "
                    + "journey_date TEXT NOT NULL, source TEXT NOT NULL, destination TEXT NOT NULL)");
            s.execute("INSERT OR IGNORE INTO users VALUES('admin','admin123')");
            s.execute("INSERT OR IGNORE INTO trains VALUES('12711','Pinakini Express')");
            s.execute("INSERT OR IGNORE INTO trains VALUES('12759','Charminar Express')");
            s.execute("INSERT OR IGNORE INTO trains VALUES('12841','Coromandel Express')");
        }
    }

    public static boolean login(String user, String pass) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username=? AND password=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static String getTrainName(String trainNo) throws SQLException {
        String sql = "SELECT train_name FROM trains WHERE train_no=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trainNo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        }
    }

    private static boolean exists(Connection c, String pnr) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM reservations WHERE pnr=?")) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static String book(String passenger, String trainNo, String trainName, String cls,
                              String date, String from, String to) throws SQLException {
        Random r = new Random();
        try (Connection c = connect()) {
            String pnr;
            do { pnr = "PNR" + (100000 + r.nextInt(900000)); } while (exists(c, pnr));
            String sql = "INSERT INTO reservations VALUES(?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, pnr);
                ps.setString(2, passenger);
                ps.setString(3, trainNo);
                ps.setString(4, trainName);
                ps.setString(5, cls);
                ps.setString(6, date);
                ps.setString(7, from);
                ps.setString(8, to);
                ps.executeUpdate();
            }
            return pnr;
        }
    }

    // Returns {pnr, passenger, trainNo, trainName, class, date, from, to} or null
    public static String[] find(String pnr) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE pnr=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                String[] row = new String[8];
                for (int i = 0; i < 8; i++) row[i] = rs.getString(i + 1);
                return row;
            }
        }
    }

    public static boolean cancel(String pnr) throws SQLException {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM reservations WHERE pnr=?")) {
            ps.setString(1, pnr);
            return ps.executeUpdate() > 0;
        }
    }
}