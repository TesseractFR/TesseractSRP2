package onl.tesseract.srp.customitem.domain.model;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

public record PartialCustomItem(@NonNull MaterialName materialName,@NonNull Quality quality) {
}
