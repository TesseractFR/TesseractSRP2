package onl.tesseract.srp.job.adapter.serverside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.port.serverside.JobRewardPort;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

@Component
public class CustomItemJobRewardPort implements JobRewardPort {
    private final CustomItemService customItemService;

    public CustomItemJobRewardPort(CustomItemService customItemService) {
        this.customItemService = customItemService;
    }

    @Override
    public void dropItem(@NotNull Material material, @NotNull Quality quality, @NotNull Coordinate coordinate) {
        customItemService.dropCustomItem(new MaterialName(material.value()), quality, coordinate);
    }
}
