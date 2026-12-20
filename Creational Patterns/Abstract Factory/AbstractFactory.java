// 1. Abstract Products (Related family of banking components)
interface Account{
    String getAccountNumber();
    double getBalance();
    void credit(double amount);
    void debit(double amount);
    String getTier();
}

interface TransactionProcessor{
    boolean executeTransfer(Account acc, String toAccountNumber, double amount);
}

interface StatementGenerator{
    void printSummary(Account acc, String lastAction);
}

// 2. Concrete Products - Family A: Retail Banking
class RetailSavingsAccount implements Account{

    private final String accountNumber;
    private double balance;

    public RetailSavingsAccount(String accountNumber, double balance){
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
    public void credit(double amount) {
        if(amount > 0) balance += amount;
    }

    @Override
    public void debit(double amount) {
      if(amount > 0 && balance >= amount) balance -= amount;
    }

    @Override
    public String getTier() {
        return "RETAIL";
    }

}

class RetailTransactionProcessor implements TransactionProcessor{
    private static final double SINGLE_TX_LIMIT = 100_000.0;

    @Override
    public boolean executeTransfer(Account acc, String toAccountNumber, double amount) {
        if(amount <= 0 || amount > SINGLE_TX_LIMIT || amount > acc.getBalance() ){
            return false;
        }

        acc.debit(amount);
        return true;
    }
}

class RetailStatementGenerator implements  StatementGenerator{

    @Override
    public void printSummary(Account acc, String lastAction) {
        System.out.println("[Retail Statement] Acct: " + acc.getAccountNumber()
                + " | Action: " + lastAction
                + " | Balance: " + acc.getBalance());
    }

}


// 3. Concrete Products - Family B: Corporate Banking
class CorporateCurrentAccount implements Account{

    private final String accountNumber;
    private double balance;
    private final double overdraftLimit;
     
    public CorporateCurrentAccount(String accountNumber, double balance, double overdraftLimit){
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.overdraftLimit = overdraftLimit;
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
    public void credit(double amount) {
        if(amount > 0) balance += amount;
    }

    @Override
    public void debit(double amount) {
        if(amount > 0 && (balance + overdraftLimit) >= amount) balance -= amount;
    }

    @Override
    public String getTier() {
        return "CORPORATE";
    }

}

class CorporateTransactionProcessor implements TransactionProcessor{

    // Corporate tier supports higher-value transfers subject to available balance/overdraft
    @Override
    public boolean executeTransfer(Account acc, String toAccountNumber, double amount) {
        if (amount <= 0) return false;
        double before = acc.getBalance();
        acc.debit(amount);
        return acc.getBalance() != before;
    }

}

class CorporateStatementGenerator implements StatementGenerator{

    @Override
    public void printSummary(Account acc, String lastAction) {
        System.out.println("[CORP AUDIT STATEMENT] Entity Acct: " + acc.getAccountNumber()
                + " | Tier: " + acc.getTier()
                + " | Tx: " + lastAction
                + " | Net Balance: " + acc.getBalance());
    }
}

// 4. Abstract Factory
interface BankingSuiteFactory {
    Account createAccount(String accountNumber, double initialBalance);
    TransactionProcessor createTransactionProcessor();
    StatementGenerator createStatementGenerator();
}

// 5. concrete factories
class RetailBankingFactory implements BankingSuiteFactory{

    @Override
    public Account createAccount(String accountNumber, double initialBalance) {
        return new RetailSavingsAccount(accountNumber, initialBalance);
    }

    @Override
    public TransactionProcessor createTransactionProcessor() {
        return new RetailTransactionProcessor();
    }

    @Override
    public StatementGenerator createStatementGenerator() {
        return new RetailStatementGenerator();
    }

}

class CorporateBankingFactory implements BankingSuiteFactory{

    @Override
    public Account createAccount(String accountNumber, double initialBalance) {
        return new CorporateCurrentAccount(accountNumber, initialBalance, 100000.00);
    }

    @Override
    public TransactionProcessor createTransactionProcessor() {
        return new CorporateTransactionProcessor();
    }

    @Override
    public StatementGenerator createStatementGenerator() {
        return new CorporateStatementGenerator();
    }

}

// 6. Client: Uses a complete, compatible family of products
class BankingOnboardingService{
    private final Account account;
    private final TransactionProcessor processor;
    private final StatementGenerator statementGenerator;

    public BankingOnboardingService(BankingSuiteFactory factory, String accountNumber, double initialBalance){
        this.account = factory.createAccount(accountNumber, initialBalance);
        this.processor = factory.createTransactionProcessor();
        this.statementGenerator = factory.createStatementGenerator();
    }

    public void transferFunds(String toAccount, double amount) {
        boolean ok = processor.executeTransfer(account, toAccount, amount);
        String status = ok ? "TRANSFER(" + amount + " -> " + toAccount + ") OK"
                           : "TRANSFER(" + amount + " -> " + toAccount + ") FAILED";
        statementGenerator.printSummary(account, status);
    }
}


public class AbstractFactory{
    public static void main(String[] args) {
        BankingSuiteFactory retailFactory = new RetailBankingFactory();
        BankingOnboardingService retailService = new BankingOnboardingService(retailFactory, "RETAIL-001", 100000.00);
        retailService.transferFunds("RET-2002", 5000.00);

        BankingSuiteFactory corpFactory = new CorporateBankingFactory();
        BankingOnboardingService corpService = new BankingOnboardingService(corpFactory, "CORP-9001", 200_000.0);
        corpService.transferFunds("CORP-8008", 450_000.0); // Uses corporate overdraft capacity

    }
}