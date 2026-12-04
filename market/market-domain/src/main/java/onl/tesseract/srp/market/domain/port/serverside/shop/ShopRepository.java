package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopDraft;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;

import java.util.List;
import java.util.Optional;

/** Port de persistance des shops. */
public interface ShopRepository {
    /** Enregistre un shop neuf et le renvoie avec son identifiant. */
    Shop create(ShopDraft draft);

    /**
     * Enregistre les conditions du shop.
     *
     * @throws ShopNotFoundException si le shop a été supprimé entre-temps
     */
    void save(Shop shop);

    /**
     * @return le shop
     * @throws ShopNotFoundException s'il n'existe pas
     */
    Shop getById(ShopId shopId);

    /** @return le shop de ce coffre, ou {@link Optional#empty()} si le coffre n'est pas un shop */
    Optional<Shop> findByLocation(ShopLocation location);

    /** @return tous les shops, liste vide si aucun */
    List<Shop> findAll();

    /** @return nombre de shops de ce propriétaire */
    int countByOwner(ShopOwner owner);

    /** Supprime le shop. Ne fait rien s'il n'existe pas. */
    void delete(ShopId shopId);
}
