package onl.tesseract.srp.contract.adapter.serverside.ticket;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.contract.adapter.serverside.jpa.entity.ContractTicketEntity;
import onl.tesseract.srp.contract.adapter.serverside.jpa.repository.ContractTicketJpaRepository;
import onl.tesseract.srp.contract.domain.model.exception.ContractTicketBalanceNotFoundException;
import onl.tesseract.srp.contract.domain.model.ticket.ContractTicketBalance;
import onl.tesseract.srp.contract.domain.port.serverside.ContractTicketRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

/**
 * Persiste le solde de tickets des joueurs dans la table {@code t_contract_player_state}, avec un cache par joueur.
 */
@Component
public class ContractTicketRepositoryJpaAdapter
        extends CachedRepositoryJpaAdapter<ContractTicketBalance, PlayerId, ContractTicketEntity, String>
        implements ContractTicketRepository {

    public ContractTicketRepositoryJpaAdapter(ContractTicketJpaRepository contractTicketJpaRepository) {
        super(contractTicketJpaRepository, AggregateCache.<PlayerId, ContractTicketBalance>builder("contractTicketBalance")
                .identifiedBy(ContractTicketBalance::playerId)
                .maximumSize(1_000)
                .expireAfterAccess(Duration.ofHours(1))
                .build());
    }

    @Override
    protected RuntimeException notFound(PlayerId id) {
        return new ContractTicketBalanceNotFoundException(id);
    }

    @Override
    protected String toEntityId(PlayerId id) {
        return id.value().toString();
    }

    @Override
    protected ContractTicketBalance toDomain(ContractTicketEntity entity) {
        return new ContractTicketBalance(new PlayerId(UUID.fromString(entity.getPlayerId())), entity.getTickets());
    }

    @Override
    protected ContractTicketEntity toEntity(ContractTicketBalance balance) {
        return new ContractTicketEntity(toEntityId(balance.playerId()), balance.tickets());
    }
}
