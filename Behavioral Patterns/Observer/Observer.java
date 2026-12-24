
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Event Payload 
 * Observer Interface
 * Subject 
 * Concrete Observer
 */

enum AccountEventType{
    CREDIT, DEBIT, FROZEN
}

// 1. Immutable Event Payload
final class AccountEvent{
    private final String accountNumber;
    private final AccountEventType type;
    private final double amount;
    private final double balanceAfter;
    private final Instant occuredAt;

    public AccountEvent(String accountNumber, AccountEventType type, double amount,double balanceAfter,Instant occuredAt){
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.type = type;
        this.balanceAfter = balanceAfter;
        this.occuredAt = occuredAt;
    }

    public String getAccountNumber() { return accountNumber; }
    public AccountEventType getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public Instant getOccurredAt() { return occuredAt; }
}

// 2. Observer Interface
interface AccountObserver{
    void onEvent(AccountEvent event);
}

// 3. Subject: ObservableBankAccount 
class ObservableBankAccount{
    private final String accountNumber;
    private double balance;
    private boolean frozen;
    private final List<AccountObserver> observers = new CopyOnWriteArrayList<>();

    public ObservableBankAccount(String accountNumber, double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }

    public void subscribe(AccountObserver observer){
        observers.add(observer);
    }

    public void unsubscribe(AccountObserver observer){
        observers.remove(observer);
    }

    public synchronized void freeze(){
        if(frozen){
            return;
        }

        frozen = true;
        AccountEvent event = new AccountEvent(accountNumber, AccountEventType.FROZEN, 0.0, balance, Instant.now());
        publish(event);
    }

    public synchronized boolean debit(double amount) {
        if (frozen || amount <= 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        AccountEvent event = new AccountEvent(accountNumber, AccountEventType.DEBIT, amount, balance, Instant.now());
        publish(event);
        return true;
    }

    public synchronized void credit(double amount) {
        if (frozen || amount <= 0) {
            return;
        }
        balance += amount;
        AccountEvent event = new AccountEvent(accountNumber, AccountEventType.CREDIT, amount, balance, Instant.now());
        publish(event);
    }

    private void publish(AccountEvent event){
        for(AccountObserver observer : observers){
            observer.onEvent(event);
        }
    }
}


// 4. Concrete Observers
class SmsAlertObserver implements AccountObserver{
    @Override
    public void onEvent(AccountEvent event) {
       System.out.println("[SMS] Account " + event.getAccountNumber()
                + " | " + event.getType() + " " + event.getAmount()
                + " | Bal: " + event.getBalanceAfter());
    }
}

class FraudVelocityObserver implements AccountObserver{
    private static final double HIGH_VALUE_THRESHOLD = 100_000.0;
    @Override
    public void onEvent(AccountEvent event) {
        if (event.getType() == AccountEventType.DEBIT && event.getAmount() >= HIGH_VALUE_THRESHOLD) {
            System.out.println("[FRAUD_ALERT] High-value debit of " + event.getAmount()
                    + " on " + event.getAccountNumber() + " at " + event.getOccurredAt());
        }
    }
}

class LedgerAuditObserver implements  AccountObserver{
    @Override
    public void onEvent(AccountEvent event) {
        System.out.println("[LEDGER_STREAM] Recorded " + event.getType()
                + " for " + event.getAccountNumber() + " (bal=" + event.getBalanceAfter() + ")");
    }
}

//Demo
public class Observer{
    public static void main(String[] args) {
        ObservableBankAccount account = new ObservableBankAccount("ACC-7701",250_000.0);

        AccountObserver sms = new SmsAlertObserver();
        AccountObserver fraud = new FraudVelocityObserver();
        AccountObserver audit =  new LedgerAuditObserver();

        account.subscribe(fraud);
        account.subscribe(sms);
        account.subscribe(audit);

        account.credit(25_000.0);
        account.debit(150_000.0);

        account.unsubscribe(sms);
        account.freeze();
    }
}