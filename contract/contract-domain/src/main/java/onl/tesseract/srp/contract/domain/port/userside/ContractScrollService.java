package onl.tesseract.srp.contract.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractId;
import onl.tesseract.srp.contract.domain.model.exception.ContractNotFoundException;
import onl.tesseract.srp.contract.domain.port.serverside.ContractRepository;
import onl.tesseract.srp.contract.domain.port.serverside.ContractScrollPort;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Donne aux autres modules l'accès aux parchemins de contrat. Un parchemin est un simple item qui porte l'identifiant
 * de son contrat : il change de main librement, et le joueur indiqué n'est que celui dont on lit ou modifie l'inventaire.
 */
public class ContractScrollService {
    private final ContractRepository contractRepository;
    private final ContractScrollPort contractScrollPort;
    private final Clock clock;

    public ContractScrollService(ContractRepository contractRepository, ContractScrollPort contractScrollPort, Clock clock) {
        this.contractRepository = contractRepository;
        this.contractScrollPort = contractScrollPort;
        this.clock = clock;
    }

    /** @return le contrat, ou {@link Optional#empty()} s'il n'existe plus ou a expiré */
    public Optional<Contract> findValidContract(ContractId contractId) {
        return contractRepository.findById(contractId).filter(contract -> !contract.isExpiredAt(clock.instant()));
    }

    /** @return les contrats encore valides des parchemins que le joueur porte, liste vide s'il n'en a aucun */
    public List<Contract> findValidContractsByHolder(PlayerId holder) {
        return contractScrollPort.findScrollsByPlayer(holder).stream()
                .map(this::findValidContract)
                .flatMap(Optional::stream)
                .toList();
    }

    /** @return {@code true} si le joueur porte le parchemin de ce contrat */
    public boolean hasScroll(PlayerId holder, ContractId contractId) {
        return contractScrollPort.hasScroll(holder, contractId);
    }

    /** @return {@code true} si le joueur est en ligne et a une case libre pour un parchemin */
    public boolean canReceiveScroll(PlayerId holder) {
        return contractScrollPort.canReceiveScroll(holder);
    }

    /** Retire le parchemin de l'inventaire du joueur. L'appelant vérifie au préalable qu'il le porte. */
    public void removeScroll(PlayerId holder, ContractId contractId) {
        contractScrollPort.removeScroll(holder, contractId);
    }

    /**
     * Recrée le parchemin du contrat et le donne au joueur. L'appelant vérifie au préalable qu'il a la place.
     *
     * @throws ContractNotFoundException si le contrat n'existe plus : son parchemin ne peut pas être recréé
     */
    public void giveScroll(PlayerId holder, ContractId contractId) {
        Contract contract = contractRepository.findById(contractId).orElseThrow(() -> new ContractNotFoundException(contractId));
        contractScrollPort.giveScroll(holder, contract);
    }
}
