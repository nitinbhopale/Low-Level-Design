
// 1. Strategy Interface
interface InterestStrategy{
    String strategyName();
    double calculateInterest(double balance, int days);
}

//2. Concrete Strategies 
class TieredSavingsInterestStrategy implements InterestStrategy{

    @Override
    public String strategyName() {
        return "TIERED_SAVINGS";
    }

    @Override
    public double calculateInterest(double balance, int days) {
        if(balance <= 0 || days <= 0) return 0.0;
        double annualRate = balance <= 100_000.0 ? 0.035 : 0.055;
        return (balance * annualRate * days) / 365;
    }
}

class FixedDepositInterestStrategy implements InterestStrategy{
    private final double annualRate;

    public FixedDepositInterestStrategy(double annualRate){
        this.annualRate = annualRate;
    }
    @Override
    public String strategyName() {
        return "FIXED_DEPOSIT";
    }

    @Override
    public double calculateInterest(double balance, int days) {
        if (balance <= 0 || days <= 0) return 0.0;
        return (balance * annualRate *  days) / 365;
    }

}


class PromotionalFlatInterestStrategy implements InterestStrategy{
    private final double flatDailyRate;

    public PromotionalFlatInterestStrategy(double flatDailyRate){
        this.flatDailyRate = flatDailyRate;
    }

    @Override
    public String strategyName() {
       return "PROMO_FLAT";
    }

    @Override
    public double calculateInterest(double balance, int days) {
        if (balance <= 0 || days <= 0) return 0.0;
        return flatDailyRate * balance * days;
    }

}

//3. Context: InterestBearingAccount
class InterestBearingAccount{
    private final String accountNumber;
    private double balance;
    private InterestStrategy strategy;
    public InterestBearingAccount(String accountNumber, double initialBalance, InterestStrategy strategy){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.strategy = strategy;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }

    public void setStrategy(InterestStrategy strategy){
        this.strategy = strategy; 
    }

    public double accruInterest(int days){
        double accrued = strategy.calculateInterest(balance, days);
        balance += accrued;
        System.out.println("[" + strategy.strategyName() + "] " + accountNumber
                + " accrued " + String.format("%.2f", accrued)
                + " over " + days + "d -> balance=" + String.format("%.2f", balance));
        return accrued;
    }

}

//4. demo
public class Strategy{
    public static void main(String[] args) {
        InterestBearingAccount account = new InterestBearingAccount("SB-9101", 250_000.0, new TieredSavingsInterestStrategy());
        account.accruInterest(30);
        // Swap accrual policy at runtime without modifying the account class
        account.setStrategy(new FixedDepositInterestStrategy(0.0725));
        account.accruInterest(90);

        account.setStrategy(new PromotionalFlatInterestStrategy(0.0002));
        account.accruInterest(15);
    }
}