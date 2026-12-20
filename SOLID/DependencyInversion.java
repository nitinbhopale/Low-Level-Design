
import java.util.Optional;


public class DependencyInversion{

}

class Account{

}

interface AccountRepository{
    void save(Account acc);
    Optional<Account> findByAccountNumber(String accountNumber);
}

class  MySQLAccountRepository implements AccountRepository{

    @Override
    public void save(Account acc) {
       // call to save the mysql database 
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
       // search from the database
       return Optional.empty();
    }
}

class InMemoryCacheRepository implements AccountRepository{

    @Override
    public void save(Account acc) {
        // put the account in memory 
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        // search in-memory cache 
        return Optional.empty();
    }
 
}