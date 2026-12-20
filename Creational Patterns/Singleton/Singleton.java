
import java.util.concurrent.atomic.AtomicLong;

final class TransactionAuditCoordinator {
    private static volatile TransactionAuditCoordinator instance;
    private final AtomicLong sequenceGenerator = new AtomicLong(100_000L);
    private final double dailyWithdrawalCap;

    private TransactionAuditCoordinator(double dailyWithdrawalCap){
        this.dailyWithdrawalCap = dailyWithdrawalCap;
    }

    public static TransactionAuditCoordinator getInstance(){
        if(instance == null){ // first check (no locking overhead once initialized)
            synchronized (TransactionAuditCoordinator.class) {
                if(instance == null){ // second check (thread-safe creation)
                    instance = new TransactionAuditCoordinator(250_000.00);
                }
            }
        }
        return instance;
    }

    public String nextTransactionId(String prefix) {
        return prefix + "-" + sequenceGenerator.incrementAndGet();
    }

    public double getDailyWithdrawalCap() {
        return dailyWithdrawalCap;
    }
}

// 2. Banking Account using the shared coordinator for transaction tracking
class Account{
    private final String accountNumber;
    private double balance;
    private double withdrawnToday;
    public Account(String accountNumber , double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
        String txId = TransactionAuditCoordinator.getInstance().nextTransactionId("DEP");
        System.out.println("[" + txId + "] Credited " + amount + " to " + accountNumber
                + " | Balance: " + balance);
    }

    public boolean withdraw(double amount) {
        TransactionAuditCoordinator coordinator = TransactionAuditCoordinator.getInstance();
        String txId = coordinator.nextTransactionId("WDR");

        if (amount <= 0 || amount > balance) {
            System.out.println("[" + txId + "] Failed withdrawal from " + accountNumber + " (insufficient funds)");
            return false;
        }
        if (withdrawnToday + amount > coordinator.getDailyWithdrawalCap()) {
            System.out.println("[" + txId + "] Failed withdrawal from " + accountNumber + " (daily cap exceeded)");
            return false;
        }

        balance -= amount;
        withdrawnToday += amount;
        System.out.println("[" + txId + "] Debited " + amount + " from " + accountNumber
                + " | Balance: " + balance);
        return true;
    }
}

// 3. Demo
public class Singleton{
    public static void main(String[] args) {
        Account savings= new Account("SB-301", 400_000.0);
        Account current = new Account("CA-902", 600_000.0);

        savings.deposit(50_000.0);
        savings.withdraw(200_000.0);
        savings.withdraw(100_000.0); // Hits the shared dailyWithdrawalCap (250,000)

        current.withdraw(150_000.0); // // Gets the next global sequence ID from the same instance

        TransactionAuditCoordinator ref1 = TransactionAuditCoordinator.getInstance();
        TransactionAuditCoordinator ref2 = TransactionAuditCoordinator.getInstance();
        System.out.println("Same coordinator instance? " + (ref1 == ref2));

    }
}