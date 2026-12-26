
//1. Context & Account
final class SettlementContext{
    private final String referenceId;
    private final String sourceAccount;
    private final String targetAccount;
    private final double principal;
    private double totalDebit;

    public SettlementContext(String referenceId, String sourceAccount, String targetAccount, double principal){
        this.referenceId = referenceId;
        this.sourceAccount = sourceAccount;
        this.targetAccount = targetAccount;
        this.principal = principal;
    }

    // all getter methods
    public String getReferenceId() { return referenceId; }
    public String getSourceAccount() { return sourceAccount; }
    public String getTargetAccount() { return targetAccount; }
    public double getPrincipal() { return principal; }
    public double getTotalDebit() { return totalDebit; }
    // setter method 
    void setTotalDebit(double totalDebit){
        this.totalDebit =  totalDebit;
    }
}

class BankAccount{
    private final String accountNumber;
    private double balance;
    private final boolean active;
    public BankAccount(String accountNumber, double initialBalance, boolean active){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.active = active;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public boolean isActive() { return active; }

    public boolean debit(double amount) {
        if (!active || amount <= 0 || balance < amount) return false;
        balance -= amount;
        return true;
    }

    public void credit(double amount) {
        if (active && amount > 0) balance += amount;
    }
}


// 2. Abstract template : Locks workflow order with `final`
abstract class SettlementProcessor{
    public final boolean settle(BankAccount source, BankAccount target, SettlementContext context){
        if(!validateAccount(source, context))
        {
            return false;
        }

        if(!validateRailRules(context)){
            System.out.println("[REJECTED_RAIL] " + context.getReferenceId());
            return false;
        }

        double fee = calculateFee(context);
        double totalDebit = context.getPrincipal() + fee;
        context.setTotalDebit(totalDebit);

        if(!source.debit(totalDebit)){
            System.out.println("[INSUFFICIENT_FUNDS] " + context.getReferenceId() + " needed=" + totalDebit);
            return false;
        }

        target.credit(context.getPrincipal());
        recordAudit(source, target, context, fee);
        afterAudit(context);
        return true;
    }  

    private boolean validateAccount(BankAccount source, SettlementContext context){
        if (!source.isActive() || context.getPrincipal() <= 0) {
            System.out.println("[INVALID_ACCOUNT] " + context.getReferenceId());
            return false;
        }
        return true;
    } 

    protected abstract boolean validateRailRules(SettlementContext context);

    protected abstract double calculateFee(SettlementContext context);

    private void recordAudit(BankAccount source, BankAccount target, SettlementContext ctx, double fee) {
        System.out.println("[LEDGER_AUDIT] " + ctx.getReferenceId()
                + " | " + source.getAccountNumber() + " -> " + target.getAccountNumber()
                + " | principal=" + ctx.getPrincipal() + " fee=" + fee
                + " | srcBal=" + source.getBalance() + " tgtBal=" + target.getBalance());
    }

    // Hook method: subclasses may override without altering core invariant
    protected void afterAudit(SettlementContext ctx) {
        // Default no-op
    }
}

// 3. Concrete Subclasses
class DomesticSettlementProcessor extends SettlementProcessor{

    @Override
    protected boolean validateRailRules(SettlementContext context) {
        return context.getPrincipal() <= 1_000_000.0;
    }

    @Override
    protected double calculateFee(SettlementContext context) {
        return context.getPrincipal() > 200_000.0 ? 25.0 : 0.0;
    }

}

class SwiftSettlementProcessor extends SettlementProcessor{

    @Override
    protected boolean validateRailRules(SettlementContext context) {
        return context.getPrincipal() >= 1_000.0;
    }

    @Override
    protected double calculateFee(SettlementContext context) {
       return 500.0 + (context.getPrincipal() * 0.0015);
    }

    @Override
    protected void afterAudit(SettlementContext context) {
        System.out.println("[SWIFT_MSG] Dispatched MT103 confirmation for " + context.getReferenceId());
    }

}


public class TemplateMethod{
    public static void main(String[] args) {
        BankAccount nostro = new BankAccount("NOSTRO-01", 2_000_000.0, true);
        BankAccount beneficiary = new BankAccount("BEN-09",50_000.0 , true);

        SettlementProcessor domestic = new DomesticSettlementProcessor();
        domestic.settle(nostro, beneficiary, new SettlementContext("SET-101", "NOSTRO-01", "BEN-09", 250_000.0));

        SettlementProcessor swift =  new SwiftSettlementProcessor();
        swift.settle(nostro, beneficiary, new SettlementContext("SET-102", "NOSTRO-01", "BEN-09", 100_000.0));
    }
}