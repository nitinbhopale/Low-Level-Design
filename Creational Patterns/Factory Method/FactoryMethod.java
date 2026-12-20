
interface Account{
    String getAccountNumber();
    double getBalance();
    void deposit(double amount);
    boolean withdraw(double amount);
    String getAccountType();
}

//2. Concrete Products
class SavingAccount implements Account{

    private final String accountNumber;
    private double balance;
    private static final double MIN_BALANCE = 1000.0;

    public SavingAccount(String accountNumber, double balance){
        this.accountNumber = accountNumber;
        this.balance = balance;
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
    public void deposit(double amount) {
        if(amount > 0) balance += amount;
    }

    @Override
    public boolean withdraw(double amount) {
        if(amount > 0 && (balance - amount) >= MIN_BALANCE){
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String getAccountType() {
        return "SAVING";
    }
}

//2.Concrete Products
class CurrentAccount implements Account{
    private final String accountNumber;
    private double balance;
    private final double overdraftLimit;

    public CurrentAccount(String accountNumber, double balance, double overdraftLimit){
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.overdraftLimit  = overdraftLimit;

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
    public void deposit(double amount) {
        if(amount > 0) balance += amount;
    }

    @Override
    public boolean withdraw(double amount) {
        if(amount > 0 && (balance + overdraftLimit) >= amount){
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }
}

// 3. Creator (Abstract class with the Factory Method)
abstract class AccountFactory{
    // Factory Method: subclasses decide which BankAccount to create
    public abstract Account createAccount(String accountNumber, double initialDeposit);

    // Template/helper workflow using the created product
    public Account createAccountWithBonus(String accountNumber, double initialDeposit, double bonus){
        Account acc = createAccount(accountNumber, initialDeposit);
        if(bonus > 0){
            acc.deposit(bonus);
        }
        return acc;
    }
}

// 4. Concrete Creators
class SavingAccountFactory extends AccountFactory{

    @Override
    public Account createAccount(String accountNumber, double initialDeposit){
        return new SavingAccount(accountNumber, initialDeposit);
    }
}

// 4. Concrete Creators
class CurrentAccountFactory extends AccountFactory{

    @Override
    public Account createAccount(String accountNumber, double initialDeposit){
        return new CurrentAccount(accountNumber, initialDeposit, 50000.00);
    }
}

// 5. Bank Transaction Service operating on the abstraction
class TransactionService {
    public void processWithdrawal(Account account, double amount) {
        System.out.println("[" + account.getAccountType() + " - " + account.getAccountNumber() + "] "
                + "Attempting withdrawal of " + amount);
        boolean success = account.withdraw(amount);
        if (success) {
            System.out.println("Withdrawal successful. Remaining balance: " + account.getBalance());
        } else {
            System.out.println("Withdrawal failed (insufficient funds or limit breach). Balance: "
                    + account.getBalance());
        }
    }

    public void processDeposit(Account account, double amount) {
        account.deposit(amount);
        System.out.println("[" + account.getAccountType() + " - " + account.getAccountNumber() + "] "
                + "Deposited " + amount + ". New balance: " + account.getBalance());
    }
}

// 6. Client Usage
public class FactoryMethod{
    public static void main(String[] args) {
        AccountFactory savingFactory = new SavingAccountFactory();
        AccountFactory currentFactory = new CurrentAccountFactory();
        TransactionService txService = new TransactionService();

       Account savAcc =  savingFactory.createAccountWithBonus("SB-101", 5000.0, 250.0);
       Account currAcc = currentFactory.createAccount("CA-202", 1000.00);

       txService.processDeposit(savAcc, 1500.0);
       txService.processWithdrawal(savAcc, 6200.0); // Fails: leaves below 1000 min balance
       txService.processWithdrawal(currAcc, 45000.0); // Succeeds using overdraft
    }
}