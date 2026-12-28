package onl.tesseract.srp.economy.adapter.userside.config;

import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;
import onl.tesseract.srp.economy.domain.port.serverside.TransactionRepository;
import onl.tesseract.srp.economy.domain.port.userside.AccountCreationService;
import onl.tesseract.srp.economy.domain.port.userside.AccountTransactionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Déclare les services de l'économie, qui n'ont aucune annotation Spring. */
@Configuration
public class EconomyProvider {

    @Bean
    public AccountCreationService accountCreationService(AccountRepository accountRepository) {
        return new AccountCreationService(accountRepository);
    }

    @Bean
    public AccountTransactionService accountTransactionService(AccountRepository accountRepository,
                                                               TransactionRepository transactionRepository) {
        return new AccountTransactionService(accountRepository, transactionRepository, Clock.systemUTC());
    }
}
