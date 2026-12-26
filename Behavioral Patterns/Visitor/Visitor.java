
import java.util.List;

//2. Visitor interface (double-dispatch overloads)
interface AccountVisitor{
    void visit(SavingsAccount account);
    void visit(CurrentAccount account);
    void visit(FixedDepositAccount account);
}

// 2. Elements Interface
interface AccountElement{
    String getAccountNumber();
    double getBalance();
    void accept(AccountVisitor visitor);
}

// 3. Concrete Element
class SavingsAccount implements AccountElement{
    private final String accountNumber;
    private final double balance;

    public SavingsAccount(String accountNumber, double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    @Override
    public String getAccountNumber() {
       return accountNumber;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    @Override
    public void accept(AccountVisitor visitor) {
        visitor.visit(this);
    }
}

class CurrentAccount implements AccountElement{
    private final String accountNumber;
    private final double balance;
    private final double overdraftLimit;
    public CurrentAccount(String accountNumber, double initialBalance,double overdraftLimit){
        this.accountNumber =accountNumber;
        this.balance = initialBalance;
        this.overdraftLimit = overdraftLimit;
    }
    
    @Override
    public String getAccountNumber() {
       return accountNumber;
    }

    public double getOverdraftLimit() { return overdraftLimit; }

    @Override
    public double getBalance() {
       return balance;
    }

    @Override
    public void accept(AccountVisitor visitor) {
       visitor.visit(this);
    }

}

class FixedDepositAccount implements AccountElement{
    private final String accountNumber;
    private final double balance;
    private final double accruedInterest;
    public FixedDepositAccount(String accountNumber, double initialBalance, double accruedInterest){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.accruedInterest = accruedInterest;
    }

    @Override
    public String getAccountNumber() {
        return accountNumber;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    @Override
    public void accept(AccountVisitor visitor) {
        visitor.visit(this);
    }

    public double getAccruedInterest() { return accruedInterest; }
}

// 4. Concrete Visitors 
class RiskWeightVisitor implements AccountVisitor{
    private double totalRiskWeightedAssets = 0.0;

    @Override
    public void visit(SavingsAccount account) {
        double rwa = account.getBalance() * 0.35;
        totalRiskWeightedAssets += rwa;
        System.out.println("[RWA] Savings " + account.getAccountNumber() + " -> " + rwa);
    }

    @Override
    public void visit(CurrentAccount account) {
       double exposure = account.getBalance() + Math.max(0.0, -account.getOverdraftLimit());
    double rwa = exposure * 0.75;
        totalRiskWeightedAssets += rwa;
        System.out.println("[RWA] Current " + account.getAccountNumber() + " -> " + rwa);
    }

    @Override
    public void visit(FixedDepositAccount account) {
        double rwa = account.getBalance() * 0.20;
        totalRiskWeightedAssets += rwa;
        System.out.println("[RWA] FD " + account.getAccountNumber() + " -> " + rwa);
    }

    public double getTotalRiskWeightedAssets(){
        return totalRiskWeightedAssets;
    }
}

class TaxAuditVisitor implements AccountVisitor{

    private double totalEstimatedTds = 0.0;

    @Override
    public void visit(SavingsAccount account) {
        double tds = account.getBalance() * 0.001;
        totalEstimatedTds += tds;
        System.out.println("[TDS] Savings " + account.getAccountNumber() + " -> " + tds);
    }

    @Override
    public void visit(CurrentAccount account) {
        System.out.println("[TDS] Current " + account.getAccountNumber() + " -> 0.0 (non-interest)");
    }

    @Override
    public void visit(FixedDepositAccount account) {
       double tds = account.getAccruedInterest() * 0.10;
        totalEstimatedTds += tds;
        System.out.println("[TDS] FD " + account.getAccountNumber() + " -> " + tds);
    }

    public double getTotalEstimatedTds() {
        return totalEstimatedTds;
    }
}

// demmo
public class Visitor{
    public static void main(String[] args) {
        List<AccountElement> portfolio = List.of(
            new SavingsAccount("SB-5001", 200_000.0),
            new CurrentAccount("CA-5002", 500_000.0, 100_000.0),
            new FixedDepositAccount("FD-5003", 1_000_000.0, 72_500.0)
        );

        RiskWeightVisitor rswVisitor = new RiskWeightVisitor();
        TaxAuditVisitor taxAuditVisitor = new TaxAuditVisitor();

        for(AccountElement element : portfolio){
            element.accept(rswVisitor);
            element.accept(taxAuditVisitor);
        } 

        System.out.println("Total RWA: " + rswVisitor.getTotalRiskWeightedAssets());
        System.out.println("Total Estimated TDS: " + taxAuditVisitor.getTotalEstimatedTds());
    }
}