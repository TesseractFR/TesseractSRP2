package onl.tesseract.srp.contract.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.contract.adapter.serverside.jpa.entity.ContractEntity;
import onl.tesseract.srp.contract.adapter.serverside.jpa.repository.ContractJpaRepository;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractDraft;
import onl.tesseract.srp.contract.domain.model.contract.ContractId;
import onl.tesseract.srp.contract.domain.model.exception.ContractNotFoundException;
import onl.tesseract.srp.contract.domain.port.serverside.ContractRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/** Persiste les contrats dans la table {@code t_contracts}, avec un cache par identifiant. */
@Component
public class ContractRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Contract, ContractId, ContractEntity, Long>
        implements ContractRepository {

    private final ContractJpaRepository contractJpaRepository;
    private final ContractMapper contractMapper;

    public ContractRepositoryJpaAdapter(ContractJpaRepository contractJpaRepository, ContractMapper contractMapper) {
        super(contractJpaRepository, AggregateCache.<ContractId, Contract>builder("contract")
                .identifiedBy(Contract::id)
                .maximumSize(5_000)
                .expireAfterAccess(Duration.ofHours(1))
                .build());
        this.contractJpaRepository = contractJpaRepository;
        this.contractMapper = contractMapper;
    }

    /**
     * Enregistre le contrat, auquel la base attribue son identifiant, et le place dans le cache.
     */
    @Override
    @Transactional
    public Contract create(ContractDraft draft) {
        Contract contract = contractMapper.toDomain(contractJpaRepository.save(contractMapper.toEntity(draft)));
        getCache().put(contract);
        return contract;
    }

    /**
     * Supprime en base les contrats expirés puis vide le cache, dont les contrats supprimés ne sont pas connus.
     */
    @Override
    @Transactional
    public int deleteExpired(Instant now) {
        int deleted = contractJpaRepository.deleteExpired(now);
        getCache().invalidateAll();
        return deleted;
    }

    @Override
    protected RuntimeException notFound(ContractId id) {
        return new ContractNotFoundException(id);
    }

    @Override
    protected Long toEntityId(ContractId id) {
        return id.value();
    }

    @Override
    protected Contract toDomain(ContractEntity entity) {
        return contractMapper.toDomain(entity);
    }

    @Override
    protected ContractEntity toEntity(Contract contract) {
        return contractMapper.toEntity(contract);
    }
}
