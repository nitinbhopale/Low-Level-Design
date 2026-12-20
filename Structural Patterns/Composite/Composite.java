
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 1.  Component: Uniform contract for individual accounts and account groups 
interface AccountComponent{
    String getName();
    double getBalance();
    boolean debit(double amount);
    void credit(double amount);
    void printStatement(String indent);
}

// 2. Leaf: Individual Bank Account
class LeafAccount implements AccountComponent{
    private final String accountNumber;
    private double balance;

    public LeafAccount(String accountNumber, double initialBalance){
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }

    @Override
    public String getName() {
        return "Account[ "+ accountNumber +" ]";
    }

    @Override
    public double getBalance() {
        return balance;
    }

    @Override
    public boolean debit(double amount) {
        if(amount <= 0 || balance < amount){
            return false;
        }
        balance -= amount;
        return true;
    }

    @Override
    public void credit(double amount) {
        if(amount > 0){
            balance += amount;
        }
    }

    @Override
    public void printStatement(String indent) {
       System.out.println(indent + "- " + getName() + " | Balance: " + balance);
    }
}

// 3. Composite: Account Group / Treasury Hierarchy (Holds leaves & nested groups)
class AccountGroup implements AccountComponent{
    private final String groupName;
    private final List<AccountComponent> children = new ArrayList<>();

    public AccountGroup(String groupName){
        this.groupName = groupName;
    }

    public void add(AccountComponent component){
        children.add(component);
    }

    public void remove(AccountComponent component){
        children.remove(component);
    }

    public List<AccountComponent> getChildren(){
        return Collections.unmodifiableList(children);
    }

    @Override
    public String getName() { return "Group[" + groupName + "]"; }

    @Override
    public double getBalance() {
        double total = 0.0;
        for (AccountComponent child : children) {
            total += child.getBalance();
        }
        return total;
    }

    // Sweeps/debits the requested amount proportionally across child components if total suffices
    @Override
    public boolean debit(double amount) {
       double available = getBalance();
       if(amount <= 0 || available < amount){
            return false;
       }

        double remaining = amount;
        for (AccountComponent child : children) {
            if(remaining <= 0) break;
            double childBal = child.getBalance();
            double take = Math.min(childBal, remaining);
            if (take > 0 && child.debit(take)) {
                remaining -= take;
            }
        }
        return remaining == 0.0;
    }

    @Override
    public void credit(double amount) {
        if(amount <= 0 || children.isEmpty()) {
            return ;
        }
        // Default: credit the first child account (or route via a dedicated sweep policy)
        children.get(0).credit(amount);
    }

    @Override
    public void printStatement(String indent) {
        System.out.println(indent + "+ " + getName() + " | Aggregate Balance: " + getBalance());
        for (AccountComponent child : children) {
            child.printStatement(indent + "  ");
        }
    }
}

// 4. Client: Transaction / Treasury Service treats leaf and composite identically
class TreasuryTransactionService{
    public void executeOutgoingPayment(AccountComponent source, AccountComponent beneficiary, double amount){
        System.out.println("Processing payment of " + amount + " from " + source.getName()
                + " to " + beneficiary.getName());
        if (!source.debit(amount)) {
            System.out.println("  FAILED: Insufficient aggregate funds in " + source.getName());
            return;
        }

        beneficiary.credit(amount);
        System.out.println("  SUCCESS: Payment settled.");
    }
}

// 5. Demo
public class Composite{
    public static void main(String[] args) {
        AccountComponent payrollAcct = new LeafAccount("PAY-101", 120_000.0);
        AccountComponent taxAcct = new LeafAccount("TAX-102", 80_000.0);
        AccountComponent opsAcct = new LeafAccount("OPS-201", 300_000.0);

        AccountGroup westZone = new AccountGroup("West Zone Treasury");
        westZone.add(payrollAcct);
        westZone.add(taxAcct);

        AccountGroup bankHierarchy = new AccountGroup("Enterprise Holding");
        bankHierarchy.add(westZone);
        bankHierarchy.add(opsAcct);

        System.out.println("--- Before Transaction ---");
        bankHierarchy.printStatement("");
        
        TreasuryTransactionService txService = new TreasuryTransactionService();
        AccountComponent vendorAcct = new LeafAccount("VND-900", 10_000.0);

        // Debits 150,000 across the composite hierarchy (120k from PAY-101 + 30k from TAX-102)
        txService.executeOutgoingPayment(westZone, vendorAcct, 150_000.0);

        System.out.println("\n--- After Transaction ---");
        bankHierarchy.printStatement("");
        vendorAcct.printStatement("");        
    }
}