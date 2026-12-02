package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Objet qui attend son propriétaire dans la boîte de retrait : invendu, annonce retirée ou achat fait avec un inventaire plein. */
public record RetrievalItem(@NonNull RetrievalItemId id, @NonNull PlayerId owner, @NonNull AuctionItem item) {
}
