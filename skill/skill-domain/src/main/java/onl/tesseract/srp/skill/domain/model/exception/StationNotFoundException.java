package onl.tesseract.srp.skill.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.skill.domain.model.station.StationKey;

/**
 * Aucune station n'est enregistrée pour ce territoire et ce skill.
 */
@Getter
public class StationNotFoundException extends RuntimeException {

    private final StationKey stationKey;

    public StationNotFoundException(StationKey stationKey) {
        super("Station not found: " + stationKey);
        this.stationKey = stationKey;
    }
}
