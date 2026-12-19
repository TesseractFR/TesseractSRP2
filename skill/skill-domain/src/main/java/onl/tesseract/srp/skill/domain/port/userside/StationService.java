package onl.tesseract.srp.skill.domain.port.userside;


import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.skill.domain.model.exception.StationNotFoundException;
import onl.tesseract.srp.skill.domain.model.station.StatType;
import onl.tesseract.srp.skill.domain.model.skill.SkillName;
import onl.tesseract.srp.skill.domain.model.station.Station;
import onl.tesseract.srp.skill.domain.model.station.StationKey;
import onl.tesseract.srp.skill.domain.model.station.StationStats;
import onl.tesseract.srp.skill.domain.port.serverside.StationRepository;
import onl.tesseract.srp.skill.domain.port.serverside.TerritoryRepository;
import lombok.NonNull;

import java.util.UUID;

public class StationService {

    final private TerritoryRepository territoryRepository;
    final private StationRepository stationRepository;

    public StationService(TerritoryRepository territoryRepository, StationRepository stationRepository) {
        this.territoryRepository = territoryRepository;
        this.stationRepository = stationRepository;
    }


    /**
     * @throws StationNotFoundException si aucune station n'est enregistrée pour cette clé
     */
    public Station getStation(StationKey key) {
        return stationRepository.getById(key);
    }

    public Station getStationByChunkCoord(ChunkCoord coord, SkillName skillName) {
        UUID territory = territoryRepository.get(coord);
        //On n'est pas dans un territoire accepté donc non améliorable donc pas défault
        if(territory == null){
            return new Station(new StationKey(skillName),new StationStats());
        }
        return getStation(new StationKey(territory, skillName));
    }

    public Station upgradeStat(@NonNull Station station, @NonNull StatType statType){
        return stationRepository.save(station.upgradeStat(statType));
    }
}
