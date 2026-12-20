import java.time.Instant;
import java.util.Objects;

// 1. Product: Immutable BankTransaction
final class BankTransaction{
    private final String transactionId;
    private final String fromAccount;
    private final String toAccount;       // Optional (used for transfers)
    private final double amount;
    private final String currency;        // Optional (defaults to "INR")
    private final String remarks;         // Optional
    private final String channel;         // Optional (defaults to "MOBILE")
    private final boolean dualApproval;   // Optional (defaults to false)
    private final Instant timestamp;

    private BankTransaction(Builder builder) {
        this.transactionId = builder.transactionId;
        this.fromAccount = builder.fromAccount;
        this.toAccount = builder.toAccount;
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.remarks = builder.remarks;
        this.channel = builder.channel;
        this.dualApproval = builder.dualApproval;
        this.timestamp = builder.timestamp;
    }

    public String getTransactionId() { return transactionId; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getRemarks() { return remarks; }
    public String getChannel() { return channel; }
    public boolean isDualApproval() { return dualApproval; }
    public Instant getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "BankTransaction{" +
                "id='" + transactionId + '\'' +
                ", from='" + fromAccount + '\'' +
                ", to='" + toAccount + '\'' +
                ", amount=" + amount + " " + currency +
                ", channel='" + channel + '\'' +
                ", dualApproval=" + dualApproval +
                ", remarks='" + remarks + '\'' +
                ", at=" + timestamp +
                '}';
    }

    // 2. Builder: Constructs BankTransaction step by step
    public static class Builder{
        // Required parameters
        private final String transactionId;
        private final String fromAccount;
        private final double amount;

        // Optional parameters with sensible defaults
        private String toAccount;
        private String currency = "INR";
        private String remarks = "";
        private String channel = "MOBILE";
        private boolean dualApproval = false;
        private Instant timestamp = Instant.now();

        public Builder(String transactionId, String fromAccount, double amount) {
            this.transactionId = Objects.requireNonNull(transactionId, "transactionId is required");
            this.fromAccount = Objects.requireNonNull(fromAccount, "fromAccount is required");
            if (amount <= 0) {
                throw new IllegalArgumentException("amount must be greater than zero");
            }
            this.amount = amount;
        }

        public Builder toAccount(String toAccount) {
            this.toAccount = toAccount;
            return this;
        }

        public Builder currency(String currency) {
            if (currency != null && !currency.isBlank()) {
                this.currency = currency;
            }
            return this;
        }

        public Builder remarks(String remarks) {
            this.remarks = remarks;
            return this;
        }

        public Builder channel(String channel) {
            if (channel != null && !channel.isBlank()) {
                this.channel = channel;
            }
            return this;
        }

        public Builder requireDualApproval(boolean dualApproval) {
            this.dualApproval = dualApproval;
            return this;
        }

        public Builder timestamp(Instant timestamp) {
            if (timestamp != null) {
                this.timestamp = timestamp;
            }
            return this;
        }

        public BankTransaction build() {
            if (dualApproval && amount < 50_000.0) {
                throw new IllegalStateException("Dual approval is only required for transactions >= 50,000");
            }
            return new BankTransaction(this);
        }
    }
}

// 3. Banking Account & Transaction Execution Context
class AccountLedger {
    private final String accountNumber;
    private double balance;

    public AccountLedger(String accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public void apply(BankTransaction tx) {
        if (!tx.getFromAccount().equals(accountNumber)) {
            throw new IllegalArgumentException("Transaction source account mismatch");
        }
        if (tx.isDualApproval()) {
            System.out.println("Queued for supervisor approval: " + tx);
            return;
        }
        if (balance < tx.getAmount()) {
            System.out.println("Rejected (insufficient balance) for tx " + tx.getTransactionId());
            return;
        }
        balance -= tx.getAmount();
        System.out.println("Executed: " + tx + " | Remaining Balance: " + balance);
    }
}

public class BuilderPattern{
    public static void main(String[] args) {
        AccountLedger checking = new AccountLedger("ACC-7788", 200_000.0);

        BankTransaction smallTransfer = new BankTransaction.Builder("TX-1001", "ACC-7788", 2_500.0)
                .toAccount("ACC-9911")
                .remarks("Utility bill split")
                .build();

        BankTransaction wireTransfer = new BankTransaction.Builder("TX-1002", "ACC-7788", 125_000.0)
                .toAccount("ACC-5500")
                .currency("INR")
                .channel("NET_BANKING")
                .requireDualApproval(true)
                .remarks("Vendor invoice #409")
                .build();     

        checking.apply(smallTransfer);
        checking.apply(wireTransfer);  
    }

}