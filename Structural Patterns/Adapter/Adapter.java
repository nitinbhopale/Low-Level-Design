
interface BankTransactionGateway{
    String getAccountNumber();
    double getBalance();
    boolean debit(double amount, String currency);
    void credit(double amount, String currency);
}

//  2. Adaptee: Incompatible legacy/third-party banking SDK (works in paise / long)
class LegacyMainframeAccountService {

    private final String acctId;
    private long balanceInPaise;

    public LegacyMainframeAccountService(String acctId, long initialBalance){
        this.acctId = acctId;
        this.balanceInPaise = initialBalance;
    }

    public String readAccId(){
        return acctId;
    }

    public long fetchLedgerPaise(){
        return balanceInPaise;
    }

    public boolean postLegacyDebit(double amountInPaise){
        if(amountInPaise <= 0 || amountInPaise > balanceInPaise){
            return false;
        }
        balanceInPaise -= amountInPaise;
        return true;
    }

    public void postLegacyCredit(double amountInPaise){
        if(amountInPaise > 0) {
            balanceInPaise += amountInPaise;
        }
    }
}

// 3. Adapter: Translates BankTransactionGateway calls to LegacyMainframeAccountService
class LegacyMainframeAdapter implements BankTransactionGateway{
    
    private final LegacyMainframeAccountService legacyService;
    
    public LegacyMainframeAdapter(LegacyMainframeAccountService legacyService){
        this.legacyService = legacyService;
    }
    
    @Override
    public String getAccountNumber() {
        return legacyService.readAccId();
    }

    @Override
    public double getBalance() {
        return legacyService.fetchLedgerPaise() / 100.0;
    }

    @Override
    public boolean debit(double amount, String currency) {
        validateCurrency(currency); 
        long paise = Math.round(amount * 100.0);
        return legacyService.postLegacyDebit(paise);
    }

    @Override
    public void credit(double amount, String currency) {
        validateCurrency(currency); 
        long paise = Math.round(amount * 100.0);
        legacyService.postLegacyCredit(paise);
    }

    private void validateCurrency(String currency) {
        if (!"INR".equalsIgnoreCase(currency)) {
            throw new IllegalArgumentException("Legacy mainframe supports INR only, got: " + currency);
        }
    }
}

// 4. Client: Bank Transaction Service works only with the Target interface
class BankingTransferService {
    public void transfer(BankTransactionGateway from, BankTransactionGateway to, double amount, String currency) {
        if (!from.debit(amount, currency)) {
            System.out.println("Transfer failed: insufficient funds in " + from.getAccountNumber());
            return;
        }
        to.credit(amount, currency);
        System.out.println("Transferred " + amount + " " + currency + " from "
                + from.getAccountNumber() + " (bal: " + from.getBalance() + ") to "
                + to.getAccountNumber() + " (bal: " + to.getBalance() + ")");
    }
}

public class Adapter{
    public static void main(String[] args) {
        LegacyMainframeAccountService legacySource = new LegacyMainframeAccountService("MF-1001", 50_000_00L); // ₹50,000
        LegacyMainframeAccountService legacyTarget = new LegacyMainframeAccountService("MF-2002", 10_000_00L); // ₹10,000

        BankTransactionGateway sourceGateway = new LegacyMainframeAdapter(legacySource);
        BankTransactionGateway targetGateway = new LegacyMainframeAdapter(legacyTarget);

        BankingTransferService transferService = new BankingTransferService();
        transferService.transfer(sourceGateway, targetGateway, 12_500.50, "INR");
    }
}