


//Don't force clients to depend on methods they don't use.

public class InterfaceSegregation{

}

interface Depositable {
    void deposite(double amount);
}

interface WithDrawable{
    void withDraw(double amount);
}

interface InterestBearing{
    void applyInterest();
}

interface LoanEligible{
    void requestLoan(double amount);
}

class SavingAccount implements Depositable, WithDrawable, InterestBearing{

    @Override
    public void deposite(double amount) {
        
    }

    @Override
    public void withDraw(double amount) {
      
    }

    @Override
    public void applyInterest() {
        
    }

}

class FixedDepositeAccount implements Depositable, InterestBearing{

    @Override
    public void deposite(double amount) {
       
    }

    @Override
    public void applyInterest() {
        
    }

}

class LoanAccount implements Depositable, LoanEligible, InterestBearing{

    @Override
    public void deposite(double amount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void requestLoan(double amount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void applyInterest() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

}