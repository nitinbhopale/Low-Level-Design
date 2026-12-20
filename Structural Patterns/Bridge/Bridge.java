/**
 * 
 * 1. Implementor (SettlementRail): Defines low-level transaction execution (settleDebit, settleCredit, railName).
 * 2. Concrete Implementors: DomesticClearingRail, InstantPaymentRail (each encapsulates rail-specific fees/limits).
 * 3. Abstraction (BankAccount): Holds a SettlementRail reference and exposes high-level banking operations (deposit, transfer).
 * 4. Refined Abstractions: SavingsAccount, CurrentAccount enforce account-level rules (minimum balance, overdraft) and delegate settlement across the bridge.
 */
// 1. Implementor: Low-level transaction settlement rail
interface SettlementRail{
    String railName();
    double calculateFee(double amount);
    boolean executeDebit(String accountNumber, double totalDebitAmount);
    void executeCredit(String accountNumber, double amount);
}

//2. Concrete Implementors
class DomesticClearingRail implements SettlementRail{

    @Override
    public String railName() {
        return "NEFT_BATCH";
    }

    @Override
    public double calculateFee(double amount) {
       return amount >= 10_000 ? 5.0 : 0.0; 
    }

    @Override
    public boolean executeDebit(String accountNumber, double totalDebitAmount) {
        System.out.println("  [" + railName() + "] Queued debit of " + totalDebitAmount + " from " + accountNumber);
        return true;
    }

    @Override
    public void executeCredit(String accountNumber, double amount) {
       System.out.println("  [" + railName() + "] Queued credit of " + amount + " to " + accountNumber);
    }

}

class InstantPaymentRail implements SettlementRail{

    @Override
    public String railName() {
        return "INSTANT_PAY";
    }

    @Override
    public double calculateFee(double amount) {
        return Math.min(amount * 0.001, 25.0);
    }

    @Override
    public boolean executeDebit(String accountNumber, double totalDebitAmount) {
        System.out.println("  [" + railName() + "] Real-time debit of " + totalDebitAmount + " from " + accountNumber);
        return true;
    }

    @Override
    public void executeCredit(String accountNumber, double amount) {
        System.out.println("  [" + railName() + "] Real-time credit of " + amount + " to " + accountNumber);
    }

}

// 3. Abstraction: BankAccount bridged to SettlementRail
abstract class BankAccount {
    protected final String accountNumber;
    protected double balance;
    protected SettlementRail rail; // bridge

    protected BankAccount(String accountNumber, double initialBalance, SettlementRail rail){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.rail = rail;
    }

    public void setRail(SettlementRail rail) {
        this.rail = rail;
    }

    public double getBalance(){
        return balance;
    }

    public void deposite(double amount){
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        rail.executeCredit(accountNumber, amount);
        balance += amount;
        System.out.println("Account " + accountNumber + " balance after deposit: " + balance);
    }

    public abstract boolean transfer(String toAcount, double amount);
}

//4. Refined Abstractions

class SavingsAccount extends BankAccount {

    private static final double MIN_BALANCE = 1_000.0;

    public SavingsAccount(String accountNumber, double initialBalance, SettlementRail rail){
        super(accountNumber, initialBalance, rail);
    }

    @Override
    public boolean transfer(String toAccount, double amount) {
       double fee = rail.calculateFee(amount);
       double totalDebit = amount + fee;
       if (amount <= 0 || (balance - totalDebit) < MIN_BALANCE) {
            System.out.println("Savings transfer rejected for " + accountNumber + " (min balance rule)");
            return false;
        }
        if (!rail.executeDebit(accountNumber, totalDebit)) return false;
        balance -= totalDebit;
        rail.executeCredit(toAccount, amount);
        System.out.println("Savings transfer -> " + toAccount + " complete. Balance: " + balance);
        return true;
    }
}

class CurrentAccount extends BankAccount{
    private final double overdraftLimit;

    public CurrentAccount(String accountNumber, double initialBalance, double overdraftLimit, SettlementRail rail) {
        super(accountNumber, initialBalance, rail);
        this.overdraftLimit = overdraftLimit;
    }
    @Override
    public boolean transfer(String toAccount, double amount) {
        double fee = rail.calculateFee(amount);
        double totalDebit = amount + fee;
        if (amount <= 0 || (balance + overdraftLimit) < totalDebit) {
            System.out.println("Current transfer rejected for " + accountNumber + " (overdraft limit)");
            return false;
        }
        if (!rail.executeDebit(accountNumber, totalDebit)) return false;
        balance -= totalDebit;
        rail.executeCredit(toAccount, amount);
        System.out.println("Current transfer -> " + toAccount + " complete. Balance: " + balance);
        return true;
    }
}

// 5. Demo
public class Bridge{
    public static void main(String[] args) {
        SettlementRail neft = new DomesticClearingRail();
        SettlementRail instant = new InstantPaymentRail();

        BankAccount savings = new SavingsAccount("SB-401",25000.00,neft);
        savings.transfer("SB-888", 12_000.00);

        // Switch settlement rail at runtime without changing SavingsAccount
        savings.setRail(instant);
        savings.transfer("SB-888", 5000.00);

        BankAccount current = new CurrentAccount("CA-501", 10_000.0, 100_000.0, instant);
        current.transfer("VEND-909", 60_000.0);
    }
}