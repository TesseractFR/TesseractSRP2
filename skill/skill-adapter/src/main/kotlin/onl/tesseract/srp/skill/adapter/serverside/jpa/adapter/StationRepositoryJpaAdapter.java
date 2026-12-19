package onl.tesseract.srp.skill.adapter.serverside.jpa.adapter;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.skill.adapter.serverside.jpa.entity.station.StationEntity;
import onl.tesseract.srp.skill.adapter.serverside.jpa.entity.station.StationEntityKey;
import onl.tesseract.srp.skill.adapter.serverside.jpa.mapper.StationMapper;
import onl.tesseract.srp.skill.adapter.serverside.jpa.repository.StationJpaRepository;
import onl.tesseract.srp.skill.domain.model.exception.StationNotFoundException;
import onl.tesseract.srp.skill.domain.model.station.Station;
import onl.tesseract.srp.skill.domain.model.station.StationKey;
import onl.tesseract.srp.skill.domain.port.serverside.StationRepository;
import org.springframework.stereotype.Component;

/**
 * Persistance JPA des stations de craft, avec un cache par station (territoire et skill).
 */
@Component
public class StationRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Station, StationKey, StationEntity, StationEntityKey>
        implements StationRepository {

    private final StationMapper stationMapper;

    public StationRepositoryJpaAdapter(StationJpaRepository stationJpaRepository, StationMapper stationMapper) {
        super(stationJpaRepository, AggregateCache.<StationKey, Station>builder("station")
                .identifiedBy(Station::key)
                .maximumSize(2_000)
                .build());
        this.stationMapper = stationMapper;
    }

    @Override
    protected RuntimeException notFound(StationKey key) {
        return new StationNotFoundException(key);
    }

    @Override
    protected StationEntityKey toEntityId(StationKey key) {
        return stationMapper.toEntity(key);
    }

    @Override
    protected Station toDomain(StationEntity entity) {
        return stationMapper.toDomain(entity);
    }

    @Override
    protected StationEntity toEntity(Station station) {
        return stationMapper.toEntity(station);
    }
}
