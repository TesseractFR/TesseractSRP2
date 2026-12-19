package onl.tesseract.srp.customItem.adapter.serverside;

import onl.tesseract.srp.common.adapter.mapper.LocationMapper;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.customitem.domain.model.CustomItem;
import onl.tesseract.srp.customitem.domain.port.serverside.ItemDropPort;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

/** Fait tomber les items custom via l'API Bukkit. */
@Component
public class BukkitItemDropPort implements ItemDropPort {

    private final CustomItemstackMapper itemstackMapper;

    public BukkitItemDropPort(CustomItemstackMapper itemstackMapper) {
        this.itemstackMapper = itemstackMapper;
    }

    @Override
    public void dropCustomItem(CustomItem customItem, Coordinate coordinate) {
        Location location = LocationMapper.toLocation(coordinate);
        location.getWorld().dropItem(location, itemstackMapper.toItemStack(customItem));
    }
}
