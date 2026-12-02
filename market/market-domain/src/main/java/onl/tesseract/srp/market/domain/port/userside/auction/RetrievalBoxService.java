package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItem;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItemId;
import onl.tesseract.srp.market.domain.model.exception.InvalidContractScrollException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughRetrievalSpaceException;
import onl.tesseract.srp.market.domain.model.exception.RetrievalItemNotFoundException;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;

import java.util.List;

/**
 * Rend aux joueurs les objets de leur boîte de retrait, quand ils ont la place. Un parchemin dont le contrat a expiré
 * ne vaut plus rien et ne peut plus être recréé : il disparaît de la boîte au lieu d'être rendu.
 */
public class RetrievalBoxService {
    private final RetrievalBoxRepository retrievalBoxRepository;
    private final AuctionInventoryPort auctionInventoryPort;
    private final ContractScrollPort contractScrollPort;

    public RetrievalBoxService(RetrievalBoxRepository retrievalBoxRepository, AuctionInventoryPort auctionInventoryPort,
                               ContractScrollPort contractScrollPort) {
        this.retrievalBoxRepository = retrievalBoxRepository;
        this.auctionInventoryPort = auctionInventoryPort;
        this.contractScrollPort = contractScrollPort;
    }

    /** @return les objets qui attendent le joueur, du plus ancien au plus récent, liste vide si aucun */
    public List<RetrievalItem> findAllItems(PlayerId player) {
        return retrievalBoxRepository.findAllByOwner(player);
    }

    /**
     * Rend un objet au joueur.
     *
     * @throws RetrievalItemNotFoundException si l'objet n'est plus dans sa boîte
     * @throws InvalidContractScrollException si c'est un parchemin dont le contrat a expiré : il est retiré de la boîte
     * @throws NotEnoughRetrievalSpaceException si son inventaire n'a pas la place
     */
    public void retrieve(PlayerId player, RetrievalItemId itemId) {
        RetrievalItem retrievalItem = retrievalBoxRepository.findById(itemId)
                .filter(foundItem -> foundItem.owner().equals(player))
                .orElseThrow(() -> new RetrievalItemNotFoundException(itemId));
        if (retrievalItem.item() instanceof ContractScroll(ContractId contractId) && !contractScrollPort.isValid(contractId)) {
            retrievalBoxRepository.delete(itemId);
            throw new InvalidContractScrollException(contractId);
        }
        if (!auctionInventoryPort.hasSpaceFor(player, retrievalItem.item())) {
            throw new NotEnoughRetrievalSpaceException(player, itemId);
        }
        retrievalBoxRepository.delete(itemId);
        auctionInventoryPort.give(player, retrievalItem.item());
    }

    /**
     * Rend au joueur tous les objets qui rentrent dans son inventaire, du plus ancien au plus récent. Les parchemins
     * expirés sont retirés de la boîte sans être rendus.
     *
     * @return nombre d'objets rendus ; les autres restent dans la boîte
     */
    public int retrieveAll(PlayerId player) {
        int retrievedCount = 0;
        for (RetrievalItem retrievalItem : retrievalBoxRepository.findAllByOwner(player)) {
            if (retrievalItem.item() instanceof ContractScroll(ContractId contractId) && !contractScrollPort.isValid(contractId)) {
                retrievalBoxRepository.delete(retrievalItem.id());
            } else if (auctionInventoryPort.hasSpaceFor(player, retrievalItem.item())) {
                retrievalBoxRepository.delete(retrievalItem.id());
                auctionInventoryPort.give(player, retrievalItem.item());
                retrievedCount++;
            }
        }
        return retrievedCount;
    }
}
