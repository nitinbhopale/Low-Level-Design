
import java.util.ArrayDeque;
import java.util.Deque;

// 1. Command Interface
interface BankCommand{
    boolean execute();
    boolean undo();
    String describe();
}

// 2. Receiver: Bank Account
class Account {
    private final String accountNumber;
    private double balance;

    public Account(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }

    public boolean debit(double amount) {
        if (amount <= 0 || balance < amount) return false;
        balance -= amount;
        return true;
    }

    public boolean credit(double amount) {
        if (amount <= 0) return false;
        balance += amount;
        return true;
    }
}

// 3. Concrete Command
class DepositeCommand implements BankCommand{

    private final String txId;
    private final Account account;
    private final double amount;
    private boolean executed;

    public DepositeCommand(String txId, Account account, double amount){
        this.txId = txId;
        this.account = account;
        this.amount = amount;
    }


    @Override
    public boolean execute() {
        if(executed) return false;
        executed = account.credit(amount);
        return true;
    }

    @Override
    public boolean undo() {
      if(!executed) return false;
      boolean undone = account.debit(amount);
      if(undone) executed = false;
      return undone;
    }

    @Override
    public String describe() {
        return txId + ": DEPOSIT " + amount + " -> " + account.getAccountNumber();
    }
}

class TransferCommand implements BankCommand{
    private final String txId;
    private final Account from;
    private final Account to;
    private final double amount;
    private boolean executed;

    public TransferCommand(String txId, Account from, Account to, double amount) {
        this.txId = txId;
        this.from = from;
        this.to = to;
        this.amount = amount;
    }

    @Override
    public boolean execute() {
        if (executed) return false;
        if (!from.debit(amount)) return false;
        to.credit(amount);
        executed = true;
        return true;
    }

    @Override
    public boolean undo() {
       if (!executed) return false;
        if (!to.debit(amount)) return false;
        from.credit(amount);
        executed = false;
        return true;
    }

    @Override
    public String describe() {
        return txId + ": TRANSFER " + amount + " (" + from.getAccountNumber() + " -> " + to.getAccountNumber() + ")";
    }
}

// 4. Invoker: Queues/executes commands and maintains undo history
class TransactionInvoker{
    private final Deque<BankCommand> history = new ArrayDeque<>();

    public boolean run(BankCommand command){
        boolean ok =  command.execute();
        if(ok){
            history.push(command);
            System.out.println("[EXECUTED] " + command.describe());
        } else {
            System.out.println("[FAILED]   " + command.describe());
        }
        return ok;
    } 

    public void undoLast(){
        if(history.isEmpty()){
            System.out.println("[UNDO] Nothing to undo.");
            return;
        }

        BankCommand last = history.pop();
        boolean undone = last.undo();
        System.out.println((undone ? "[UNDONE]   " : "[UNDO_ERR] ") + last.describe());
    }
}


public class Command{
    public static void main(String[] args) {
        Account savings = new Account("SB-1001", 50_000.0);
        Account checking = new Account("CA-2002", 10_000.0);
        TransactionInvoker invoker = new TransactionInvoker();
        invoker.run(new DepositeCommand("TX-1", savings, 15_000.0));
        invoker.run(new TransferCommand("TX-2", savings, checking, 25_000.0));

        System.out.println("Balances -> SB: " + savings.getBalance() + ", CA: " + checking.getBalance());

        // Compensating reversal of TX-2
        invoker.undoLast();
        System.out.println("After undo -> SB: " + savings.getBalance() + ", CA: " + checking.getBalance());
    }
}