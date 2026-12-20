/**
 * classes should be open for extension but closed for modification. In doing so, we stop 
 * ourselves from modifying existing code and causing potential new bugs
 */
public class OpenClosed{

}

// open for extension, closed for modification...never modify the existing the class 
// extend it and add new feature to it 
class Account{

}

class LoanAccount extends Account{
    // loan specific thing put here 
}

class ESCROWAccount extends Account{
 // ESCROW account specific things put here 
}

class TradeAccount extends Account{
 // trade account specific things put here 
}


// in the above we also acheive the singleResponsiblity bcoz we should not messed up the account class
// for the type 