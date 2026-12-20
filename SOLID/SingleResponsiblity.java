
/**
 *  this principle states that a class should only have one responsibility. Furthermore, it should only
 *  have one reason to change.
 */
public class SingleResponsiblity{

}

/**
 * this is class which holds the account information in Bank System 
 * contains only getter/setter/toString of instance field 
 * method which related to the class functionality only be there 
 * 
 */

//Getter,Setter, toString 
class Account {
    private int id;
    private Long accountNumber;
    private String bank;
    private Long ifscCode;
    private Balance bal;

}

/**
 * don't mixup the balance in account class it will break the SOLID principle
 */
class Balance{
    private Double currentBalance;
    // OD limit + current Balance
    private Double availableBalance;

    
}