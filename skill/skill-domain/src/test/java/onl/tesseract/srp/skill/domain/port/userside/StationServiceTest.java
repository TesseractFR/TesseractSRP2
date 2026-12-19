package onl.tesseract.srp.skill.domain.port.userside;

import onl.tesseract.srp.skill.domain.model.exception.StationNotFoundException;
import onl.tesseract.srp.skill.domain.model.skill.SkillName;
import onl.tesseract.srp.skill.domain.model.station.StatType;
import onl.tesseract.srp.skill.domain.model.station.Station;
import onl.tesseract.srp.skill.domain.model.station.StationKey;
import onl.tesseract.srp.skill.domain.model.station.StationStats;
import onl.tesseract.srp.skill.domain.port.serverside.StationRepository;
import onl.tesseract.srp.skill.domain.port.serverside.TerritoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StationServiceTest {

    private static final StationKey KEY = new StationKey(UUID.randomUUID(), new SkillName("forgeron"));

    private StationRepository stationRepository;
    private StationService service;

    @BeforeEach
    void setUp() {
        stationRepository = mock(StationRepository.class);
        when(stationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        service = new StationService(mock(TerritoryRepository.class), stationRepository);
    }

    @Test
    void getStation_withUnknownKey_throwsStationNotFound() {
        when(stationRepository.getById(KEY)).thenThrow(new StationNotFoundException(KEY));

        assertThrows(StationNotFoundException.class, () -> service.getStation(KEY));
    }

    @Test
    void upgradeStat_savesUpgradedStation() {
        Station station = new Station(KEY, new StationStats());

        Station upgraded = service.upgradeStat(station, StatType.TIER);

        verify(stationRepository).save(upgraded);
        assertEquals(station.getStatLevel(StatType.TIER) + 1, upgraded.getStatLevel(StatType.TIER));
    }
}
