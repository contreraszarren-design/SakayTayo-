package sakaytayo.repo;

import java.util.List;
import java.util.Optional;
import sakaytayo.model.Account;

public class AccountRepository extends Repository<Account> {
    @Override protected List<Account> items() { return db.accounts; }
    @Override protected String idOf(Account a) { return a.getEmail(); }

    public Optional<Account> findByEmail(String email) {
        return find(email.trim().toLowerCase());
    }
}
