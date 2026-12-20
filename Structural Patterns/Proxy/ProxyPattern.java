
interface BankAccountService{
    String getAccountNumber();
    double getBalance(String callerRole);
    void credit(String callerRole, double amount);
    boolean debit(String callerRole, double amount);
}

// 2. Real Subject: Actual Account implementation
class RealBankAccount implements  BankAccountService{
    private final String accountNumber;
    private double balance;

    public RealBankAccount(String accountNumber, double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }


    @Override
    public String getAccountNumber() {
       return accountNumber;
    }

    @Override
    public double getBalance(String callerRole) {
        return balance;
    }

    @Override
    public void credit(String callerRole, double amount) {
        if (amount > 0) balance += amount;
    }

    @Override
    public boolean debit(String callerRole, double amount) {
       if (amount <= 0 || balance < amount) return false;
        balance -= amount;
        return true;
    }
    
}

// 3. Proxy: Protection + Lazy Initialization + audit gateKeeper
class ProtectedBankAccountProxy implements BankAccountService{
    private final String accountNumber;
    private final double initialBalance;
    private final boolean frozen;
    private final double proxyDebitLimit;
    private RealBankAccount realAccount; // Lazily initialized 

    protected ProtectedBankAccountProxy(String accountNumber, double initialBalance, boolean frozen, double proxyDebitLimit){
        this.accountNumber = accountNumber;
        this.initialBalance = initialBalance;
        this.frozen = frozen;
        this.proxyDebitLimit = proxyDebitLimit;
    }

    private RealBankAccount getOrLoadRealAccount(){
        if(realAccount == null) {
            realAccount = new RealBankAccount(accountNumber, initialBalance);
        }
        return realAccount;
    }

    @Override
    public String getAccountNumber() {
        return accountNumber;
    }

    @Override
    public double getBalance(String callerRole) {
        if(!hasReadAccess(callerRole)){
            throw new SecurityException("Access denied: role " + callerRole + " cannot read balance");
        }
        return getOrLoadRealAccount().getBalance(callerRole);
    }

    private boolean hasReadAccess(String role){
        return "OWNER".equals(role) || "TELLER".equals(role) || "AUDITOR".equals(role);
    }

    @Override
    public void credit(String callerRole, double amount) {
            if (frozen) {
                    System.out.println("[PROXY BLOCKED] Account " + accountNumber + " is FROZEN for credits.");
                    return;
                }
                getOrLoadRealAccount().credit(callerRole, amount);
                System.out.println("[PROXY AUDIT] role=" + callerRole + " credit=" + amount);
    }

    @Override
    public boolean debit(String callerRole, double amount) {
        if (frozen) {
            System.out.println("[PROXY BLOCKED] Account " + accountNumber + " is FROZEN.");
            return false;
        }

        if (!"TELLER".equals(callerRole) && !"SYSTEM_SETTLEMENT".equals(callerRole)) {
            System.out.println("[PROXY DENIED] Role " + callerRole + " cannot debit " + accountNumber);
            return false;
        }

        if (amount > proxyDebitLimit) {
            System.out.println("[PROXY ESCALATE] Amount " + amount + " exceeds limit " + proxyDebitLimit);
            return false;
        }

        boolean ok = getOrLoadRealAccount().debit(callerRole, amount);
        System.out.println("[PROXY AUDIT] role=" + callerRole + " debit=" + amount + " ok=" + ok);
        return ok;
    }

}

public class ProxyPattern{
    public static void main(String[] args) {
        BankAccountService account = new ProtectedBankAccountProxy("ACC-606", 150_000.0, false, 50_000.0);

        // Read triggers lazy load of RealBankAccount
        System.out.println("Balance: " + account.getBalance("OWNER"));

        // Denied: customer role cannot directly debit
        account.debit("CUSTOMER", 10_000.0);

        // Escalated: exceeds proxy debit limit
        account.debit("TELLER", 75_000.0);

        // Allowed: within limit and authorized role
        account.debit("TELLER", 25_000.0);
        System.out.println("Updated Balance: " + account.getBalance("AUDITOR"));
    }
}