
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;


//1.Memento: Immutable snapshot of encapsulated account state
final class AccountSnapshot{
    private final String accountNumber;
    private final double balance;
    private final String status;
    private final Instant capturedAt;

    AccountSnapshot(String accountNumber,double balance, String status, Instant capturedAt) {
        this.accountNumber = Objects.requireNonNull(accountNumber);
        this.balance = balance;
        this.status = Objects.requireNonNull(status);
        this.capturedAt = Objects.requireNonNull(capturedAt);
    }

    String getAccountNumber() { return accountNumber; }
    double getBalance() { return balance; }
    String getStatus() { return status; }
    Instant getCapturedAt() { return capturedAt; }
}

//2. Originator: BankAccount creates & restores its own snapshot
class BankAccount{

    private final String accountNumber;
    private double balance;
    private String status;

    public BankAccount(String accountNumber, double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.status = "ACTIVE";
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getStatus() { return status; }

    public boolean debit(double amount) {
        if (!"ACTIVE".equals(status) || amount <= 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }

    public void credit(double amount) {
        if ("ACTIVE".equals(status) && amount > 0) {
            balance += amount;
        }
    }

    public void freeze() {
        this.status = "FROZEN";
    }

    public AccountSnapshot saveSnapshot(){
        return new AccountSnapshot(accountNumber, balance, status, Instant.now());
    }

    public void restore(AccountSnapshot snapshot){
        Objects.requireNonNull(snapshot, "snapshot cannot be null");
        if(!this.accountNumber.equals(snapshot.getAccountNumber())) {
            throw new IllegalArgumentException("Snapshot account mismatch: "+ snapshot.getAccountNumber());
        }
        this.balance = snapshot.getBalance();
        this.status = snapshot.getStatus();
    }
}

// 3. CareTaker: Manages checkpoints without inspecting/mutation account state
class AccountCheckPointHistory{
    private final Deque<AccountSnapshot> checkpoints = new ArrayDeque<>();

    public void push(AccountSnapshot snapshot){
        checkpoints.push(snapshot);
    }

    public AccountSnapshot pop(){
        return checkpoints.pop();
    }

    public boolean isEmpty(){
        return checkpoints.isEmpty();
    }
}

// Actual demo
public class Memento{
    public static void main(String[] args) {
        BankAccount account = new BankAccount("SB-101",100_000.0);
        AccountCheckPointHistory history = new AccountCheckPointHistory();

        // checkpoint 1 Initial state
        history.push(account.saveSnapshot());

        // simulated batch operations 
        account.debit(25000.00);
        history.push(account.saveSnapshot());

        account.debit(60_000.0);
        account.freeze();
        System.out.println("After risky batch -> balance=" + account.getBalance() + ", status=" + account.getStatus());

        // rollback to checkpoint 2 
        AccountSnapshot prev = history.pop();
        if(prev != null){
            account.restore(prev);
        }

        System.out.println("After 1st rollback -> balance=" + account.getBalance() + ", status=" + account.getStatus());

        // Rollback to checkpoint 1
        AccountSnapshot initial = history.pop();
        if (initial != null) {
            account.restore(initial);
        }
        System.out.println("After 2nd rollback -> balance=" + account.getBalance() + ", status=" + account.getStatus());
    }
}