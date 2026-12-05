package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionItemEmbeddable;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionItemKind;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import org.springframework.stereotype.Component;

/** Convertit les objets de l'hôtel des ventes du domaine en embeddables JPA et inversement. */
@Component
public class AuctionItemMapper {

    public AuctionItemEmbeddable toEmbeddable(AuctionItem item) {
        AuctionItemEmbeddable embeddable = new AuctionItemEmbeddable();
        switch (item) {
            case CustomItemLot(MaterialName material, Quality quality, ItemQuantity quantity) -> {
                embeddable.setKind(AuctionItemKind.CUSTOM_ITEM);
                embeddable.setMaterial(material.value());
                embeddable.setQuality(quality);
                embeddable.setQuantity(quantity.value());
            }
            case ContractScroll(ContractId contractId) -> {
                embeddable.setKind(AuctionItemKind.CONTRACT_SCROLL);
                embeddable.setQuantity(1);
                embeddable.setContractId(contractId.value());
            }
        }
        return embeddable;
    }

    public AuctionItem toDomain(AuctionItemEmbeddable embeddable) {
        return switch (embeddable.getKind()) {
            case CUSTOM_ITEM -> new CustomItemLot(new MaterialName(embeddable.getMaterial()), embeddable.getQuality(),
                    new ItemQuantity(embeddable.getQuantity()));
            case CONTRACT_SCROLL -> new ContractScroll(new ContractId(embeddable.getContractId()));
        };
    }
}
