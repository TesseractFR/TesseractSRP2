package onl.tesseract.srp.market.domain.model.auction;

/** Objet vendu à l'hôtel des ventes : un lot d'items custom ou un parchemin de contrat. */
public sealed interface AuctionItem permits CustomItemLot, ContractScroll {
}
