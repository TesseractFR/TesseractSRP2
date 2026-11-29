package onl.tesseract.srp.common.adapter.serverside;

import onl.tesseract.srp.common.adapter.mapper.CoordinateMapper;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.PlayerLocationPort;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Lit la présence et la position des joueurs via l'API Bukkit. */
@Component
public class BukkitPlayerLocationPort implements PlayerLocationPort {

    @Override
    public Optional<Coordinate> findLocation(PlayerId playerId) {
        return findPlayer(playerId).map(player -> CoordinateMapper.toCoordinate(player.getLocation()));
    }

    @Override
    public boolean isOnline(PlayerId playerId) {
        return findPlayer(playerId).isPresent();
    }

    private Optional<Player> findPlayer(PlayerId playerId) {
        return Optional.ofNullable(Bukkit.getPlayer(playerId.value()));
    }
}
