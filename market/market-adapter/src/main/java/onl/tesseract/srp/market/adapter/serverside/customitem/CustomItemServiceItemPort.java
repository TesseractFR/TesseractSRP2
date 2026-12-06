package onl.tesseract.srp.market.adapter.serverside.customitem;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import org.springframework.stereotype.Component;

/** Dit si un matériau est un item custom au moyen de {@link CustomItemService}. */
@Component
public class CustomItemServiceItemPort implements CustomItemPort {

    private final CustomItemService customItemService;

    public CustomItemServiceItemPort(CustomItemService customItemService) {
        this.customItemService = customItemService;
    }

    @Override
    public boolean isCustomMaterial(MaterialName material) {
        return customItemService.isCustomMaterial(material);
    }
}
