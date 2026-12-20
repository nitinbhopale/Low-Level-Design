
class Account{
    private final String accountNumber;
    private double balance;

    public Account(String accountNumer, double initialBalance){
        this.accountNumber = accountNumer;
        this.balance = initialBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance(){
        return balance;
    }

    public boolean debit(double amount){
        if(amount <= 0 || balance < amount){
            return false;
        }

        balance -= amount;
        return true;
    }

    public void credit(double amount) {
        if (amount > 0) balance += amount;
    }
}

// 2. Component Interface 
interface TransactionProcessor{
    boolean execute(Account fromAccount, Account toAccount, double amount);
}

// 3. Concrete Component: Core balance transfer
class CoreTransactionProcessor implements TransactionProcessor{

    @Override
    public boolean execute(Account fromAccount, Account toAccount, double amount) {
        if(!fromAccount.debit(amount)) return false;
        toAccount.credit(amount);
        return true;
    }
}

// 4. Base Decorator 
class TransactionDecorator implements TransactionProcessor{
    protected final TransactionProcessor delegate;

    protected TransactionDecorator(TransactionProcessor delegate){
        this.delegate = delegate;
    }
    
    @Override
    public boolean execute(Account fromAccount, Account toAccount, double amount) {
       return delegate.execute(fromAccount, toAccount, amount);
    }
}

// 5. Concrete Decorators 
class FraudCheckDecorator extends TransactionDecorator{
    private final double maxAllowedAmount;
    public FraudCheckDecorator(TransactionProcessor delegate, double maxAllowedAmount) {
        super(delegate);
        this.maxAllowedAmount = maxAllowedAmount;
    }

    @Override
    public boolean execute(Account fromAccount, Account toAccount, double amount) {
        if (amount > maxAllowedAmount) {
            System.out.println("[FRAUD BLOCK] Transfer of " + amount + " from "
                    + fromAccount.getAccountNumber() + " exceeds limit " + maxAllowedAmount);
            return false;
        }
        return super.execute(fromAccount, toAccount, amount);
    }
}

class FeeChargingDecorator extends TransactionDecorator{
    private final double feeAmount;

    public FeeChargingDecorator(TransactionProcessor delegate, double feeAmount) {
        super(delegate);
        this.feeAmount = feeAmount;
    }

    @Override
    public boolean execute(Account fromAccount, Account toAccount, double amount) {
        if (fromAccount.getBalance() < amount + feeAmount) {
            System.out.println("[FEE CHECK] Insufficient balance for amount + fee (" + feeAmount + ")");
            return false;
        }
        boolean ok = super.execute(fromAccount, toAccount, amount);
        if (ok) {
            fromAccount.debit(feeAmount);
            System.out.println("[FEE] Deducted " + feeAmount + " from " + fromAccount.getAccountNumber());
        }
        return ok;
    }
}

class AuditLoggingDecorator extends TransactionDecorator{
    
    public AuditLoggingDecorator(TransactionProcessor delegate) {
        super(delegate);
    }
    
    @Override
    public boolean execute(Account from, Account to, double amount) {
        System.out.println("[AUDIT START] " + from.getAccountNumber() + " -> "
                + to.getAccountNumber() + " | amount=" + amount);
        boolean result = super.execute(from, to, amount);
        System.out.println("[AUDIT END] status=" + (result ? "SUCCESS" : "FAILED")
                + " | sourceBalance=" + from.getBalance());
        return result;
    }
}

public class Decorator{
    public static void main(String[] args) {
        Account savings = new Account("SB-701", 100_000.0);
        Account merchant = new Account("MRC-808",5_000.0);

        // Compose behaviors dynamically at runtime (order matters: Audit -> Fraud -> Fee -> Core)
        TransactionProcessor pipeline = new AuditLoggingDecorator(
                                            new FraudCheckDecorator(
                                                new FeeChargingDecorator(
                                                    new CoreTransactionProcessor(), 25.0), 50_000.0));
        pipeline.execute(savings, merchant, 20_000.0); // Succeeds + charges fee + logs
        pipeline.execute(savings, merchant, 75_000.0); // Blocked by fraud decorator                                            
    }
}