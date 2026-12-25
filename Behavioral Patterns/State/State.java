// state interface -> context -> concrete class

//1. State Interface
interface AccountState{
    String name();
    boolean credit(StatefulBankAccount acc, double amount);
    boolean debit(StatefulBankAccount acc, double amount);
    boolean freeze(StatefulBankAccount acc);
    boolean activate(StatefulBankAccount acc);
    boolean close(StatefulBankAccount acc);
}


//2. Context: StatefulBankAccount
class StatefulBankAccount{
    private final String accountNumber;
    private double balance;
    private AccountState state;
    public StatefulBankAccount(String accountNumber, double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.state = new PendingKycState();
    }

    // getter methods
    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getStateName() { return state.name(); }

    void setState(AccountState state){
        this.state = state;
    }

    void addBalance(double amount){
        this.balance += amount;
    }

    void subtractBalance(double amount){
        this.balance -= amount;
    }

    public boolean credit(double amount){
        return state.credit(this, amount);
    }

    public boolean debit(double amount){
        return state.debit(this, amount);
    }

    public boolean close(){
        return state.close(this);
    }

    public boolean activate(){
        return state.activate(this);
    }

    public boolean freeze(){
        return state.freeze(this);
    }
}

// 3. Concrete class 
class PendingKycState implements AccountState{

    @Override
    public String name() {
        return "PENDING_KYC";
    }

    @Override
    public boolean credit(StatefulBankAccount acc, double amount) {
        if (amount <= 0) return false;
        acc.addBalance(amount);
        System.out.println("[PENDING_KYC] Credited " + amount + " to " + acc.getAccountNumber());
        return true;
    }

    @Override
    public boolean debit(StatefulBankAccount acc, double amount) {
        System.out.println("[PENDING_KYC] Debit blocked for " + acc.getAccountNumber() + " (KYC incomplete)");
        return false;
    }

    @Override
    public boolean freeze(StatefulBankAccount acc) {
        acc.setState(new FrozenState());
        return true;
    }

    @Override
    public boolean activate(StatefulBankAccount acc) {
       acc.setState(new ActiveState());
       System.out.println("[STATE] " + acc.getAccountNumber() + " -> ACTIVE");
       return true;
    }

    @Override
    public boolean close(StatefulBankAccount acc) {
        acc.setState(new ClosedState());
        return true;
    }
    
}

class FrozenState implements AccountState{

    @Override
    public String name() {
        return "FROZEN";
    }

    @Override
    public boolean credit(StatefulBankAccount acc, double amount) {
        System.out.println("[FROZEN] Credit held for " + acc.getAccountNumber());
        return false;
    }

    @Override
    public boolean debit(StatefulBankAccount acc, double amount) {
        System.out.println("[FROZEN] Debit blocked for " + acc.getAccountNumber());
        return false;
    }

    @Override
    public boolean freeze(StatefulBankAccount acc) {
        return true;
    }

    @Override
    public boolean activate(StatefulBankAccount acc) {
        acc.setState(new ActiveState());
        System.out.println("[STATE] " + acc.getAccountNumber() + " -> ACTIVE");
        return true;
    }

    @Override
    public boolean close(StatefulBankAccount acc) {
        System.out.println("[FROZEN] Unfreeze before closing " + acc.getAccountNumber());
        return false;
    }
}

class ActiveState implements AccountState{

    @Override
    public String name() {
        return "ACTIVE";
    }

    @Override
    public boolean credit(StatefulBankAccount acc, double amount) {
       if (amount <= 0) return false;
        acc.addBalance(amount);
        return true;
    }

    @Override
    public boolean debit(StatefulBankAccount acc, double amount) {
       if (amount <= 0 || acc.getBalance() < amount) {
            System.out.println("[ACTIVE] Debit rejected for " + acc.getAccountNumber());
            return false;
        }
        acc.subtractBalance(amount);
        return true;
    }

    @Override
    public boolean freeze(StatefulBankAccount acc) {
        acc.setState(new FrozenState());
        System.out.println("[STATE] " + acc.getAccountNumber() + " -> FROZEN");
        return true;
    }

    @Override
    public boolean activate(StatefulBankAccount acc) {
       return true;
    }

    @Override
    public boolean close(StatefulBankAccount acc) {
        if (acc.getBalance() != 0.0) {
            System.out.println("[ACTIVE] Cannot close " + acc.getAccountNumber() + " with non-zero balance");
            return false;
        }
        acc.setState(new ClosedState());
        System.out.println("[STATE] " + acc.getAccountNumber() + " -> CLOSED");
        return true;
    }
}

class ClosedState implements AccountState{

    @Override
    public String name() {
        return "CLOSED";
    }

    @Override
    public boolean credit(StatefulBankAccount acc, double amount) {
        return false;
    }

    @Override
    public boolean debit(StatefulBankAccount acc, double amount) {
        return false;
    }

    @Override
    public boolean freeze(StatefulBankAccount acc) {
        return false;
    }

    @Override
    public boolean activate(StatefulBankAccount acc) {
        return false;
    }

    @Override
    public boolean close(StatefulBankAccount acc) {
        return true;
    }
}
public class State{
    public static void main(String[] args) {
        StatefulBankAccount acc = new StatefulBankAccount("ACC-8801", 10_000.0);
        
        acc.debit(2000.0); // Blocked: PENDING_KYC
        acc.activate();
        acc.debit(5_000.0);   // Allowed: ACTIVE
        acc.freeze();
        acc.debit(1_000.0); // Blocked: FROZEN
        acc.activate();
        acc.debit(5_000.0); // Allowed: ACTIVE (balance now 0.0)
        acc.close(); // Transitions to CLOSED
        acc.credit(1_000.0); // Rejected: CLOSED
        System.out.println("Final -> state=" + acc.getStateName() + ", balance=" + acc.getBalance());
    }
}