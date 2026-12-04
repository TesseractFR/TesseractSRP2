package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.InvalidLotQuantityException;

/**
 * Lot d'items custom du module customItem, tous du même matériau et de la même qualité.
 *
 * @param quantity nombre d'items du lot, au moins 1
 */
public record CustomItemLot(@NonNull MaterialName material, @NonNull Quality quality, @NonNull ItemQuantity quantity) implements AuctionItem {

    /** @throws InvalidLotQuantityException si le lot est vide : la quantité vient de la saisie du joueur */
    public CustomItemLot {
        if (quantity.isZero()) {
            throw new InvalidLotQuantityException(quantity);
        }
    }
}
