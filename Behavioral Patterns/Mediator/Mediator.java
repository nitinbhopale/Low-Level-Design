
import java.util.HashMap;
import java.util.Map;


//1. Mediator interface
interface BankingMediator{
    void registerAccount(BankAccount account);
    boolean transfer(String fromAccount, String toAccount, double amount);
}

class BankAccount{
    private final String accountNumber;
    private double balance;

    private BankAccount(String accountNumber, double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    public static BankAccount open(String accountNumber, double initialBalance, BankingMediator mediator){
        BankAccount acc = new BankAccount(accountNumber, initialBalance);
        mediator.registerAccount(acc);
        return acc;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    boolean debit(double amount) {
        if (amount <= 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }

    void credit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
}

//3.Supporting Colleague Services
class FraudScreeningColleague{
    public boolean isClean(String fromAcct, String toAcct, double amount) {
        return amount <= 300_000.0;
    }
}

class AuditLogColleague{
    public void record(String message){
        System.out.println("[AUDIT] " + message);
    }
}

// 4. Concrete Mediator: Centralizes transaction coordination
class ClearingHouseMediator implements BankingMediator{
    private final Map<String, BankAccount> accounts = new HashMap<>();
    private final FraudScreeningColleague fraudService = new FraudScreeningColleague();
    private final AuditLogColleague auditService = new AuditLogColleague();


    @Override
    public void registerAccount(BankAccount account) {
       accounts.put(account.getAccountNumber(), account);
    }

    @Override
    public boolean transfer(String fromAccount, String toAccount, double amount) {
        BankAccount from = accounts.get(fromAccount);
        BankAccount to = accounts.get(toAccount);

        if (from == null || to == null || fromAccount.equals(toAccount)) {
            auditService.record("REJECTED invalid account pair: " + fromAccount + " -> " + toAccount);
            return false;
        }
        if (!fraudService.isClean(fromAccount, toAccount, amount)) {
            auditService.record("FLAGGED by fraud check: " + amount + " from " + fromAccount);
            return false;
        }

        double fee = amount > 50_000.0 ? 10.0 : 0.0;
        if (!from.debit(amount + fee)) {
            auditService.record("FAILED insufficient balance in " + fromAccount + " for " + amount + " + fee " + fee);
            return false;
        }

        to.credit(amount);
        auditService.record("SETTLED " + amount + " (fee " + fee + ") : " + fromAccount + " -> " + toAccount
                + " | Balances[" + from.getAccountNumber() + "=" + from.getBalance()
                + ", " + to.getAccountNumber() + "=" + to.getBalance() + "]");
        return true;
    }
}

public class Mediator{
    public static void main(String[] args) {
        BankingMediator clearingHouse = new ClearingHouseMediator();
        BankAccount savings = BankAccount.open("SB-1101", 200_000.0, clearingHouse);
        BankAccount current = BankAccount.open("CA-2202", 25_000.0, clearingHouse);

        clearingHouse.transfer(savings.getAccountNumber(), current.getAccountNumber(), 500.00);
        clearingHouse.transfer(savings.getAccountNumber(), current.getAccountNumber(), 400_000.0);
    }
}