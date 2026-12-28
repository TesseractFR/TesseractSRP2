package onl.tesseract.srp.economy.adapter.serverside.jpa;

import lombok.NonNull;
import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.economy.adapter.serverside.jpa.entity.AccountEntity;
import onl.tesseract.srp.economy.adapter.serverside.jpa.repository.AccountJpaRepository;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.exception.AccountNotFoundException;
import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.UUID;

/**
 * Persiste les comptes dans la table {@code t_economy_account}, avec un cache par compte.
 * <p>
 * Le solde d'un compte change en mémoire avant l'enregistrement, et le cache partage l'instance. Si l'enregistrement
 * échoue, le compte est donc retiré du cache : la prochaine lecture reprend le solde de la base.
 */
@Component
public class AccountRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Account, AccountId, AccountEntity, UUID>
        implements AccountRepository {

    private final AccountMapper accountMapper;
    private final TransactionTemplate transactionTemplate;

    public AccountRepositoryJpaAdapter(AccountJpaRepository accountJpaRepository, AccountMapper accountMapper,
                                       PlatformTransactionManager transactionManager) {
        super(accountJpaRepository, AggregateCache.<AccountId, Account>builder("economyAccount")
                .identifiedBy(Account::getId)
                .maximumSize(2_000)
                .expireAfterAccess(Duration.ofMinutes(15))
                .build());
        this.accountMapper = accountMapper;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public Account save(@NonNull Account account) {
        try {
            return super.save(account);
        } catch (RuntimeException exception) {
            getCache().evict(account.getId());
            throw exception;
        }
    }

    @Override
    public void saveTransfer(@NonNull Account source, @NonNull Account destination) {
        // Le try entoure la transaction : son ouverture et sa validation peuvent aussi échouer.
        try {
            transactionTemplate.executeWithoutResult(status -> {
                super.save(source);
                super.save(destination);
            });
        } catch (RuntimeException exception) {
            getCache().evict(source.getId());
            getCache().evict(destination.getId());
            throw exception;
        }
    }

    @Override
    protected RuntimeException notFound(AccountId id) {
        return new AccountNotFoundException(id);
    }

    @Override
    protected UUID toEntityId(AccountId id) {
        return id.value();
    }

    @Override
    protected Account toDomain(AccountEntity entity) {
        return accountMapper.toDomain(entity);
    }

    @Override
    protected AccountEntity toEntity(Account account) {
        return accountMapper.toEntity(account);
    }
}
