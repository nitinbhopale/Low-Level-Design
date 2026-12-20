
import java.util.HashMap;
import java.util.Map;

// 1. SubSystem classes
class Account{
    private final String accountNumber;
    private final boolean active;
    private double balance;

    public Account(String accountNumber, double balance, boolean active) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.active = active;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public boolean isActive() { return active; }

    public void debit(double amount) { balance -= amount; }
    public void credit(double amount) { balance += amount; }
}

class AccountValidationService{
    public boolean validateForTransfer(Account source, Account target, double amount){
        if(source == null || target == null) return false;
        if (!source.isActive() || !target.isActive()) return false;
        return amount > 0 && source.getBalance() >= amount;
    }
}

class ComplianceScreeningService{
    public boolean isAllowed(String fromAcct, String toAcct, double amount){
        // Placeholder for AML / sanctions / velocity screening
        return amount <= 500_000.0;
    }

}

class FeeCalculatorService{
    public double calculateTransferFee(double amount) {
        return amount > 25_000.0 ? 15.0 : 0.0;
    }
}

class LedgerPostingService {
    public void postDoubleEntry(Account source, Account target, double amount, double fee) {
        source.debit(amount + fee);
        target.credit(amount);
    }
}

class NotificationService {
    public void sendReceipt(String fromAcct, String toAcct, double amount, double fee) {
        System.out.println("[ALERT] Transfer " + amount + " (fee " + fee + ") from "
                + fromAcct + " to " + toAcct + " completed.");
    }
}

// 2. Facade: Unified Entry point for banking Transaction
class BankingTransactionFacade{
    private final Map<String, Account> accounts = new HashMap<>();
    private final AccountValidationService validator = new AccountValidationService();
    private final ComplianceScreeningService compliance = new ComplianceScreeningService();
    private final FeeCalculatorService feeCalculator = new FeeCalculatorService();
    private final LedgerPostingService ledger = new LedgerPostingService();
    private final NotificationService notifier = new NotificationService();

    public void registerAccount(Account acct){
        accounts.put(acct.getAccountNumber(), acct);
    }

    public boolean transferFunds(String fromAccountNumber, String toAccountNumber, double amount){
        Account source = accounts.get(fromAccountNumber);
        Account target = accounts.get(toAccountNumber);

        double fee = feeCalculator.calculateTransferFee(amount);
        if (!validator.validateForTransfer(source, target, amount + fee)) {
            System.out.println("[REJECTED] Validation/balance check failed for " + fromAccountNumber);
            return false;
        }

        if (!compliance.isAllowed(fromAccountNumber, toAccountNumber, amount)) {
            System.out.println("[BLOCKED] Compliance check failed for transfer of " + amount);
            return false;
        }

        ledger.postDoubleEntry(source, target, amount, fee);
        notifier.sendReceipt(fromAccountNumber, toAccountNumber, amount, fee);
        return true;
    }
}

// client : clean, decoupled call site
public class Facade{
    public static void main(String[] args) {
        BankingTransactionFacade bankFacade = new BankingTransactionFacade();
        bankFacade.registerAccount(new Account("ACC-101", 100_000.0, true));
        bankFacade.registerAccount(new Account("ACC-202", 10_000.0, true));

        bankFacade.transferFunds("ACC-101", "ACC-202", 30_000.0);
        bankFacade.transferFunds("ACC-101", "ACC-202", 900_000.0); // Blocked by compliance
    }
}