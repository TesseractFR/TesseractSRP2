package onl.tesseract.srp.skill.domain.port.serverside;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.skill.domain.model.station.Station;
import onl.tesseract.srp.skill.domain.model.station.StationKey;

/**
 * Persistance des stations de craft des territoires.
 */
public interface StationRepository extends Repository<Station, StationKey> {
}
