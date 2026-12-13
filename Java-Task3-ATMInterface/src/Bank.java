import java.util.HashMap;
import java.util.Map;

public class Bank {
    private final Map<String, Account> accounts = new HashMap<>();

    public void addAccount(Account a) { accounts.put(a.getUserId(), a); }

    public Account find(String userId) { return accounts.get(userId); }

    public Account authenticate(String userId, String pin) {
        Account a = accounts.get(userId);
        return (a != null && a.checkPin(pin)) ? a : null;
    }
}