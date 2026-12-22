
import java.time.Instant;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

enum TransactionType{
    DEPOSITE, WITHDRWAL, TRANSFER
}

final class BankTransaction{
    private final String transactionId;
    private final TransactionType type;
    private final double amount;
    private final Instant timestamp;

    public BankTransaction(String transactionId,TransactionType type,double amount,Instant timestamp){
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public String getTransactionId() { return transactionId; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public Instant getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return transactionId + " | " + type + " | " + amount + " | " + timestamp;
    }
}

// 2. Aggregate (Iterable) holding BankAccount transactions
class BankAccount implements Iterable<BankTransaction>{
    private final String accountNumber;
    private double balance;
    private final List<BankTransaction> transactions = new ArrayList<>();

    public BankAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }

    public void recordDeposite(String txId, double amount){
        balance += amount;
        transactions.add(new BankTransaction(txId, TransactionType.DEPOSITE, amount, Instant.now()));
    }

    public boolean recordWithdrawal(String txId, double amount){
        if(amount <= 0 || balance < amount) return false;
        balance -= amount;
        transactions.add(new BankTransaction(txId, TransactionType.WITHDRWAL, amount, Instant.now()));
        return true;
    }

    public boolean recordTransferOut(String txId, double amount){
        if(amount <= 0 || balance < amount) return false;
        balance -= amount;
        transactions.add(new BankTransaction(txId, TransactionType.TRANSFER, amount, Instant.now()));
        return true;
    }

    // Default iterator: chronological read-only traversal
    @Override
    public Iterator<BankTransaction> iterator() {
        return new ChronologicalTransactionIterator(transactions);
    }

    // Custom iterator: high-value outgoing transactions (WITHDRAWAL or TRANSFER >= threshold)
    public Iterator<BankTransaction> highValueDebitIterator(double minAmount){
        return new HighValueDebitIterator(transactions, minAmount);
    }
    
}

// Concrete Iterators
class ChronologicalTransactionIterator implements Iterator<BankTransaction>{

    private List<BankTransaction> entries;
    private int cursor = 0;

    public ChronologicalTransactionIterator(List<BankTransaction> entries){
        this.entries = entries;
    }

    @Override
    public boolean hasNext() {
        return cursor < entries.size();
    }

    @Override
    public BankTransaction next() {
        if(!hasNext()) throw new NoSuchElementException();
        return entries.get(cursor++);
    }
}

class HighValueDebitIterator implements Iterator<BankTransaction>{
    private final List<BankTransaction> entries;
    private final double minAmount;
    private int cursor = 0;
    private BankTransaction nextMatch;

    public HighValueDebitIterator(List<BankTransaction> entries, double minAmount){
        this.entries = entries;
        this.minAmount = minAmount;
        advance();
    }

    private void advance(){
        nextMatch = null;
        while(cursor < entries.size()){
            BankTransaction tx = entries.get(cursor++);
            boolean isDebit = tx.getType() == TransactionType.WITHDRWAL || tx.getType() == TransactionType.TRANSFER;
            if(isDebit && tx.getAmount() >= minAmount){
                nextMatch = tx;
                break;
            }
        }
    }

    @Override
    public boolean hasNext() {
        return nextMatch != null;
    }

    @Override
    public BankTransaction next() {
       if(nextMatch == null) throw new NoSuchElementException();
       BankTransaction current = nextMatch;
       advance();
       return current;
    }
}

public class IteratorDesignPattern{
    public static void main(String[] args) {
        BankAccount account = new BankAccount("ACC-3050", 100_000.0);
        account.recordDeposite("TX-1", 50_000.00);
        account.recordWithdrawal("TX-2", 5000.00);
        account.recordTransferOut("TX-3", 75000.00);
        account.recordWithdrawal("TX-4", 12000.00);

        System.out.println("=== Full Statement (" + account.getAccountNumber() + ") ===");
        for (BankTransaction tx : account) {
            System.out.println("  " + tx);
        }

        System.out.println("\n=== High-Value Debits (>= 50,000) ===");
        Iterator<BankTransaction> alerts = account.highValueDebitIterator(50_000.00);
        while(alerts.hasNext()){
            System.out.println("  FLAGGED: " + alerts.next());
        }

    }
}