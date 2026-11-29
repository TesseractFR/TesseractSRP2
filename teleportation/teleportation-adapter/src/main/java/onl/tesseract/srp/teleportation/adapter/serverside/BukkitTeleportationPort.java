package onl.tesseract.srp.teleportation.adapter.serverside;

import onl.tesseract.srp.common.adapter.mapper.LocationMapper;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationPort;
import org.bukkit.Bukkit;

import java.util.Optional;

@org.springframework.stereotype.Component
public class BukkitTeleportationPort implements TeleportationPort {

    @Override
    public boolean isDestinationChunkLoaded(Coordinate destination) {
        return LocationMapper.toLocation(destination).getChunk().isLoaded();
    }

    @Override
    public void teleport(PlayerId playerId, Coordinate destination) {
        Optional.ofNullable(Bukkit.getPlayer(playerId.value()))
                .ifPresent(player -> player.teleport(LocationMapper.toLocation(destination)));
    }
}
