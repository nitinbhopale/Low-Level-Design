//1. Domain mode: account & Transaction Request
class Account{
    private final String accountNumber;
    private final boolean active;
    private double balance;

    public Account(String accountNumber, double balance, boolean active) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.active = active;
    }

    public String getAccountNumber() { return accountNumber; }
    public boolean isActive() { return active; }
    public double getBalance() { return balance; }

    public boolean debit(double amount) {
        if (amount <= 0 || balance < amount) return false;
        balance -= amount;
        return true;
    }
}

class TransactionRequest{
    private final String transactionId;
    private final double amount;
    private final String channel;
    private boolean approved;

    public TransactionRequest(String transactionId, double amount, String channel){
        this.transactionId = transactionId;
        this.amount = amount;
        this.channel = channel;
    }

    public String getTransactionId() { return transactionId; }
    public double getAmount() { return amount; }
    public String getChannel() { return channel; }
    public boolean isApproved() { return approved; }
    public void markApproved() { this.approved = true; }
}

// 2. Handler Base 
abstract class TransactionHandler{
    private TransactionHandler next;
    
    public TransactionHandler linkWith(TransactionHandler next){
        this.next = next;
        return next;
    }

    public boolean handle(Account account, TransactionRequest request){
        if(!check(account, request)){
            return false;
        }

        if(next == null){
            return true;
        }
        return next.handle(account, request);
    }

    protected abstract boolean check(Account account, TransactionRequest request);
}

// 3. Concrete Handlers
class AccountEligibilityHandler extends TransactionHandler{

    @Override
    protected boolean check(Account account, TransactionRequest request) {
        if(!account.isActive()){
            System.out.println("[BLOCKED] " + request.getTransactionId() + ": Account " + account.getAccountNumber() + " is inactive/frozen.");
            return false;
        }

        if(request.getAmount() <= 0 || account.getBalance() < request.getAmount()){
            System.out.println("[REJECTED] " + request.getTransactionId() + ": Insufficient balance.");
            return false;
        }
        return true;
    }
    
}

class TellerApprovalHandler extends TransactionHandler{
    private static final double LIMIT = 25_000.0;

    @Override
    protected boolean check(Account account, TransactionRequest request) {
         if (request.getAmount() <= LIMIT) {
            request.markApproved();
            System.out.println("[TELLER APPROVED] " + request.getTransactionId() + " for " + request.getAmount());
         }   

        return true; // Continue down chain so higher-tier/compliance checks still run if needed
    }

}

class ManagerApprovalHandler extends TransactionHandler{
    private static final double LIMIT = 200_000.0;

    @Override
    protected boolean check(Account account, TransactionRequest request) {
       if(!request.isApproved() && request.getAmount() <= LIMIT){
            request.markApproved();
            System.out.println("[MANAGER APPROVED] " + request.getTransactionId() + " for " + request.getAmount());
       }
       return true;
    }
}

class ComplianceReviewHandler extends TransactionHandler {

    private static final double AUTO_CLEAR_LIMIT = 200_000.0;

    @Override
    protected boolean check(Account account, TransactionRequest request) {
        if(request.getAmount() > AUTO_CLEAR_LIMIT){
            System.out.println("[ESCALATED] " + request.getTransactionId()
                    + " (" + request.getAmount() + ") requires Risk/Compliance committee sign-off.");
            return false;
        }
        return true;
    }

}

// 4. Execution Service
class TransactionPipeline{
    private final TransactionHandler chain;

    public TransactionPipeline(TransactionHandler chain){
        this.chain = chain;
    }

    public void processWithdrawal(Account account, TransactionRequest request){
        boolean passed = chain.handle(account, request);
        if(!passed || !request.isApproved()){
            System.out.println("Transaction " + request.getTransactionId() + " NOT posted. Balance: " + account.getBalance());
            return;
        }
        account.debit(request.getAmount());
        System.out.println("Transaction " + request.getTransactionId() + " POSTED. Remaining Balance: " + account.getBalance());
    }
}


public class ChainOfResponsibility{
    public static void main(String[] args) {
        Account account = new Account("ACC-1200", 600_000.0, true);
        Account acc2 = new Account("ACC-001", 900000, false);
        TransactionHandler head = new AccountEligibilityHandler();
        head.linkWith(new TellerApprovalHandler())
        .linkWith(new ManagerApprovalHandler())
        .linkWith(new ComplianceReviewHandler());

        TransactionPipeline pipeline = new TransactionPipeline(head);
        
        pipeline.processWithdrawal(account, new TransactionRequest("TX-1", 15_000.0, "BRANCH"));
        pipeline.processWithdrawal(account, new TransactionRequest("TX-2", 120_000.0, "NET_BANKING"));
        pipeline.processWithdrawal(account, new TransactionRequest("TX-3", 350_000.0, "WIRE"));

        pipeline.processWithdrawal(acc2, new TransactionRequest("TX-4",90000, "NEFT"));
    }
}