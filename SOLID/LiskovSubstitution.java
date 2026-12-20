/**
 * Subtypes must be substitutable for their base type without breaking correctness.
 */
public class LiskovSubstitution{

}

interface WithDrawable{
    void withDraw(Double amount);
}

interface InterestBearing{
    void interestBearing(Double amount);
}

class Account implements WithDrawable, InterestBearing {
    protected Double balance;

    @Override
    public void withDraw(Double amount) {
        // withdraw money 
    }

    @Override
    public void interestBearing(Double amount) {
       // calculate the interest 
    }

    


}

class FixedDepositeAccount implements InterestBearing{
    @Override
    public void interestBearing(Double amount) {
       // calculate the interest 
    }
}