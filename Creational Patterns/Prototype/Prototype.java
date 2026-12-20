
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;



// 1. Prototype interface
interface TransactionPrototype{
    BankTransaction copy();
}

// 2. Nested mutable/configurable component (copied deeply to avoid shared-state bugs)
final class TransactionPolicy{
    private final String currency;
    private final String channel;
    private final double feePercentage;
    private final boolean requiresDualApproval;

    public TransactionPolicy(String currency, String channel, double feePercentage, boolean  requiresDualApproval){
        this.currency =currency;
        this.channel = channel;
        this.feePercentage = feePercentage;
        this.requiresDualApproval = requiresDualApproval;
    }

    // copy constructor for safe duplication 
    public TransactionPolicy(TransactionPolicy other){
        this.currency = other.currency;
        this.channel = other.channel;
        this.feePercentage = other.feePercentage;
        this.requiresDualApproval = other.requiresDualApproval;
    }

    public String getCurrency() { return currency; }
    public String getChannel() { return channel; }
    public double getFeePercentage() { return feePercentage; }
    public boolean isRequiresDualApproval() { return requiresDualApproval; }

    @Override
    public String toString() {
        return currency + "/" + channel + " (fee=" + feePercentage + "%, dualApproval=" + requiresDualApproval + ")";
    }
}


// 3. Concrete prototype :BankTransaction
class BankTransaction implements TransactionPrototype{

    private String transactionId;
    private final String fromAccount;
    private String toAccount;
    private double amount;
    private LocalDate valueDate;
    private String remarks;
    private TransactionPolicy transactionPolicy;

    public BankTransaction(String transactionId,String fromAccount,String toAccount,double amount,LocalDate valueDate,String remarks,TransactionPolicy transactionPolicy){
        this.transactionId = transactionId;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.valueDate = valueDate;
        this.remarks = remarks;
        this.transactionPolicy = transactionPolicy;
    }

    // deep copy constructor (preferred over raw Object.clone() in modern Java)
    public BankTransaction(BankTransaction prototype){
        this.transactionId = prototype.transactionId;
        this.fromAccount = prototype.fromAccount;
        this.toAccount = prototype.toAccount;
        this.amount = prototype.amount;
        this.valueDate = prototype.valueDate;
        this.remarks = prototype.remarks;
        this.transactionPolicy = new TransactionPolicy(prototype.transactionPolicy);
    }

    @Override
    public BankTransaction copy() {
        return new BankTransaction(this);
    }

    public BankTransaction withDetails(String txnId, String toAccount, double amount, LocalDate valueDate, String remarks){
        this.transactionId = txnId;
        this.toAccount = toAccount;
        this.amount = amount;
        this.valueDate = valueDate;
        this.remarks = remarks;
        return this;
    }

    public String getTransactionId() { return transactionId; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public double getAmount() { return amount; }
    public double getTotalDebitAmount() {
        return amount + (amount * transactionPolicy.getFeePercentage() / 100.0);
    }
    public TransactionPolicy getPolicy() { return transactionPolicy; }

    @Override
    public String toString() {
        return "BankTransaction{" +
                "id='" + transactionId + '\'' +
                ", " + fromAccount + " -> " + toAccount +
                ", amount=" + amount +
                ", totalWithFee=" + getTotalDebitAmount() +
                ", date=" + valueDate +
                ", remarks='" + remarks + '\'' +
                ", policy=[" + transactionPolicy + "]" +
                '}';
    }
}

// 4. prototype registry for pre-configuration banking template 
class TransactionTemplateRegistry{

    private final Map<String, BankTransaction> templates = new HashMap<>();
    public void register(String key, BankTransaction bankTransaction){
        templates.put(key, bankTransaction);
    }

    public BankTransaction getClone(String key){
        BankTransaction prototype = templates.get(key);
        if(prototype == null){
            throw new IllegalArgumentException("Unknown transaction template:"+key);
        }
        return prototype.copy();
    }
}

// 5. Account & Batch Execution
class BankAccount{
    private final String accountNumber;
    private double balance;

    public BankAccount(String accountNumber, double balance){
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public void execute(BankTransaction txn){
        if(!txn.getFromAccount().equals(accountNumber)){
            throw new IllegalArgumentException("Account mismatch for txn "+ txn.getTransactionId());
        }

        double debit = txn.getTotalDebitAmount();
        if(balance < debit) {
            System.out.println("Failed (insufficient balance) for " + txn.getTransactionId());
            return;
            }
            balance -= debit;
            System.out.println("Posted: " + txn + " | Balance left: " + balance);
        }
}

public class Prototype{
    public static void main(String[] args) {
        BankAccount payrollAccount = new BankAccount("CORP-PAY-01",500_000.0);
        // Register a pre-configured standing-instruction prototype once
        TransactionTemplateRegistry registry = new TransactionTemplateRegistry();
        TransactionPolicy payrollPolicy = new TransactionPolicy("INR", "NEFT_BATCH", 0.1, false);
        BankTransaction salaryTemplate = new BankTransaction(
            "TEMPLATE",
            "CORP-PAY-01",
            null,
            0.0,
            LocalDate.of(2026, 12, 31),
            "Monthly Salary",
            payrollPolicy
        );

        registry.register("SALARY_NEFT", salaryTemplate);

        // Clone and customize for individual employees
        BankTransaction emp1Tx = registry.getClone("SALARY_NEFT")
        .withDetails("TX-EMP-101", "EMP-ACC-501", 85_000.0, LocalDate.of(2026, 12, 31), "Salary - Dec 2026");
        BankTransaction emp2Tx = registry.getClone("SALARY_NEFT")
        .withDetails("TX-EMP-102", "EMP-ACC-502", 92_000.0, LocalDate.of(2026, 12, 31), "Salary - Dec 2026");
        payrollAccount.execute(emp1Tx);
        payrollAccount.execute(emp2Tx);
    }
}
