package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopDraft;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;

import java.util.List;
import java.util.Optional;

/**
 * Port de persistance des shops. {@link #save} enregistre les conditions du shop et lève
 * {@link ShopNotFoundException} si le shop a été supprimé entre-temps ; {@link #getById} la lève si le shop
 * n'existe pas.
 */
public interface ShopRepository extends Repository<Shop, ShopId> {
    /** Enregistre un shop neuf et le renvoie avec son identifiant. */
    Shop create(ShopDraft draft);

    /** @return le shop de ce coffre, ou {@link Optional#empty()} si le coffre n'est pas un shop */
    Optional<Shop> findByLocation(ShopLocation location);

    /** @return tous les shops, liste vide si aucun */
    List<Shop> findAll();

    /** @return nombre de shops de ce propriétaire */
    int countByOwner(ShopOwner owner);
}
