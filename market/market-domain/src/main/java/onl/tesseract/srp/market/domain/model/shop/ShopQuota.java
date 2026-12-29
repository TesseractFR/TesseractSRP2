package onl.tesseract.srp.market.domain.model.shop;

/**
 * Shops d'un propriétaire, et nombre de shops que son grade ou son rang lui permet d'avoir.
 *
 * @param ownedShops shops déjà créés
 * @param maxShops   shops autorisés
 */
public record ShopQuota(int ownedShops, int maxShops) {

    /** Vérifie qu'aucun nombre n'est négatif. */
    public ShopQuota {
        if (ownedShops < 0 || maxShops < 0) {
            throw new IllegalArgumentException("Quota de shops négatif : " + ownedShops + " / " + maxShops);
        }
    }

    /** @return {@code true} si le propriétaire ne peut plus créer de shop */
    public boolean isReached() {
        return ownedShops >= maxShops;
    }
}
