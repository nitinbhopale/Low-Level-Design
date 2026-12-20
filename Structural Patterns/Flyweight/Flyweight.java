
import java.util.HashMap;
import java.util.Map;


// 1.Flyweight : Immutable, Sharable intrinsic transaction metadata
final class TransactionProfile{
    private final String rail;
    private final String currency;
    private final double feePercentage;
    private final String clearingWindow;

    public TransactionProfile(String rail, String currency, double feePercentage, String clearingWindow){
        this.rail = rail;
        this.currency = currency;
        this.feePercentage = feePercentage;
        this.clearingWindow = clearingWindow;
    }

    public double calculateFee(double amount){
        return amount * (feePercentage/100.0);
    }

    public String describe(){
        return rail + "/" + currency + " [" + clearingWindow + ", fee=" + feePercentage + "%]";
    }
}

// 2. Flyweight factory: Pools and reuses shared TransactionProfile instances
class TransactionProfileFactory{
    private static final Map<String, TransactionProfile> POOL = new HashMap<>();

    public static TransactionProfile getProfile(String rail, String currency){
        String key = rail + ":" + currency;
        return POOL.computeIfAbsent(key, k -> createProfile(rail, currency));
    }

    private static TransactionProfile createProfile(String rail, String currency){
        if ("NEFT".equalsIgnoreCase(rail)) {
            return new TransactionProfile("NEFT", currency, 0.05, "HALF_HOURLY_BATCH");
        }

        if ("UPI".equalsIgnoreCase(rail)) {
            return new TransactionProfile("UPI", currency, 0.0, "REAL_TIME_24x7");
        }

        return new TransactionProfile(rail, currency, 0.25, "STANDARD_SETTLEMENT");
    }

    public static int poolSize() {
        return POOL.size();
    }
}


// 3. Context: Holds extrinsic per-transaction state+reference to shared Flyweight
class BankTransaction{
    private final String transactionId;
    private final String accountNumber;
    private final double amount;
    private final TransactionProfile profile;
    
    public BankTransaction(String transactionId, String accountNumber, double amount, TransactionProfile profile){
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.profile = profile;
    }

    public double totalDebit() {
        return amount + profile.calculateFee(amount);
    }

    public void postTo(Account account) {
        double debit = totalDebit();
        if (account.debit(debit)) {
            System.out.println("Posted " + transactionId + " on " + account.getAccountNumber()
                    + " | amt=" + amount + " | totalDebit=" + debit
                    + " | profile=" + profile.describe()
                    + " | bal=" + account.getBalance());
        } else {
            System.out.println("Failed " + transactionId + " (insufficient balance)");
        }
    }
}

// 4. Account 
class Account {
    private final String accountNumber;
    private double balance;

    public Account(String accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }

    public boolean debit(double amount) {
        if (amount <= 0 || balance < amount) return false;
        balance -= amount;
        return true;
    }
}


public class Flyweight{
   public static void main(String[] args) {
        Account acc = new Account("ACC-900", 250_000.0);
    BankTransaction tx1 = new BankTransaction(
                "TX-1", "ACC-900", 10_000.0, TransactionProfileFactory.getProfile("NEFT", "INR"));
    BankTransaction tx2 = new BankTransaction(
                "TX-2", "ACC-900", 20_000.0, TransactionProfileFactory.getProfile("NEFT", "INR"));
    BankTransaction tx3 = new BankTransaction(
                "TX-3", "ACC-900", 5_000.0, TransactionProfileFactory.getProfile("UPI", "INR"));
    tx1.postTo(acc);
    tx2.postTo(acc);
    tx3.postTo(acc);
    System.out.println("Unique flyweight profiles in pool: " + TransactionProfileFactory.poolSize());
    System.out.println("tx1 and tx2 share same profile? " + (tx1.getClass() != null
                && TransactionProfileFactory.getProfile("NEFT", "INR")
                == TransactionProfileFactory.getProfile("NEFT", "INR")));
   }

}