package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.SellerGrade;

/** Port d'accès au grade des vendeurs de l'hôtel des ventes. */
public interface SellerGradePort {

    /** @return le grade actuel du joueur */
    SellerGrade getSellerGrade(PlayerId player);
}
