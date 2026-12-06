package onl.tesseract.srp.commission.domain.model.commission;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

/**
 * Item identifié par son matériau et sa qualité, tel qu'une commission le prend en compte.
 *
 * @param materialName nom du matériau de l'item
 * @param quality      qualité de l'item
 */
public record CommissionItem(@NonNull MaterialName materialName, @NonNull Quality quality) {
}
