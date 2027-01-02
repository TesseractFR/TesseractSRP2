package onl.tesseract.srp.territory.domain.port.userside.campement;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.territory.domain.model.campement.Campement;
import onl.tesseract.srp.territory.domain.model.campement.CampementChunk;
import onl.tesseract.srp.territory.domain.model.enums.result.ClaimResult;
import onl.tesseract.srp.territory.domain.model.enums.result.UnclaimResult;
import onl.tesseract.srp.territory.domain.port.serverside.CampementRepository;
import onl.tesseract.srp.territory.domain.port.serverside.PlayerCampementMessagingRepository;
import onl.tesseract.srp.territory.domain.port.serverside.SrpPlayerRepository;
import onl.tesseract.srp.territory.domain.port.serverside.TerritoryChunkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CampementServiceTest {
    private static final UUID OWNER_ID = UUID.randomUUID();
    private static final String WORLD = "aeris";

    private CampementRepository campementRepository;
    private TerritoryChunkRepository territoryChunkRepository;
    private CampementService campementService;
    private Campement campement;

    @BeforeEach
    void setUp() {
        campementRepository = mock(CampementRepository.class);
        territoryChunkRepository = mock(TerritoryChunkRepository.class);
        campementService = new CampementService(campementRepository, territoryChunkRepository,
                mock(EventPublisher.class), mock(SrpPlayerRepository.class), mock(PlayerCampementMessagingRepository.class));
        campement = new Campement(OWNER_ID, 1, new Coordinate(0, 0, 0, new ChunkCoord(0, 0, WORLD)));
        campement.claimInitialChunks();
        when(campementRepository.findByPlayer(OWNER_ID)).thenReturn(campement);
    }

    @Test
    void createCampement_savesCampementAndItsInitialChunk() {
        UUID newOwnerId = UUID.randomUUID();
        ChunkCoord spawnChunk = new ChunkCoord(100, 100, WORLD);

        campementService.createCampement(newOwnerId, new Coordinate(1600, 64, 1600, spawnChunk));

        verify(campementRepository).save(any());
        verify(territoryChunkRepository).save(new CampementChunk(spawnChunk, new Campement(newOwnerId, 0, new Coordinate(0, 0, 0, spawnChunk))));
    }

    @Test
    void claimChunk_savesOnlyClaimedChunk() {
        ChunkCoord claimedChunk = new ChunkCoord(1, 0, WORLD);

        ClaimResult result = campementService.claimChunk(OWNER_ID, claimedChunk);

        assertEquals(ClaimResult.SUCCESS, result);
        verify(territoryChunkRepository).save(new CampementChunk(claimedChunk, campement));
        verify(campementRepository, never()).save(any());
    }

    @Test
    void claimChunk_savesNothingWhenChunkIsNotAdjacent() {
        ClaimResult result = campementService.claimChunk(OWNER_ID, new ChunkCoord(5, 5, WORLD));

        assertEquals(ClaimResult.NOT_ADJACENT, result);
        verify(territoryChunkRepository, never()).save(any());
        verify(campementRepository, never()).save(any());
    }

    @Test
    void unclaimChunk_deletesOnlyUnclaimedChunk() {
        ChunkCoord claimedChunk = new ChunkCoord(1, 0, WORLD);
        campement.claimChunk(claimedChunk, OWNER_ID);

        UnclaimResult result = campementService.unclaimChunk(OWNER_ID, claimedChunk);

        assertEquals(UnclaimResult.SUCCESS, result);
        verify(territoryChunkRepository).deleteById(claimedChunk);
        verify(campementRepository, never()).save(any());
    }

    @Test
    void unclaimChunk_deletesNothingWhenChunkIsSpawn() {
        UnclaimResult result = campementService.unclaimChunk(OWNER_ID, new ChunkCoord(0, 0, WORLD));

        assertEquals(UnclaimResult.IS_SPAWN_CHUNK, result);
        verify(territoryChunkRepository, never()).deleteById(any());
    }

    @Test
    void createCampement_savesNothingWhenPlayerAlreadyHasCampement() {
        campementService.createCampement(OWNER_ID, new Coordinate(1600, 64, 1600, new ChunkCoord(100, 100, WORLD)));

        verify(campementRepository, never()).save(any());
        verify(territoryChunkRepository, never()).save(any());
    }

    @Test
    void createCampementAsStaff_savesNothingInSpawnWorld() {
        campementService.createCampementAsStaff(UUID.randomUUID(), UUID.randomUUID(),
                new Coordinate(1600, 64, 1600, new ChunkCoord(100, 100, "elysea")));

        verify(campementRepository, never()).save(any());
    }

    @Test
    void createCampementAsStaff_savesCampementAndItsInitialChunk() {
        UUID newOwnerId = UUID.randomUUID();
        ChunkCoord spawnChunk = new ChunkCoord(100, 100, WORLD);

        campementService.createCampementAsStaff(UUID.randomUUID(), newOwnerId, new Coordinate(1600, 64, 1600, spawnChunk));

        verify(campementRepository).save(any());
        verify(territoryChunkRepository).save(new CampementChunk(spawnChunk, new Campement(newOwnerId, 0, new Coordinate(0, 0, 0, spawnChunk))));
    }

    @Test
    void claimChunk_savesNothingWhenAnotherCampementIsTooClose() {
        ChunkCoord claimedChunk = new ChunkCoord(1, 0, WORLD);
        Campement otherCampement = new Campement(UUID.randomUUID(), 1, new Coordinate(0, 0, 0, new ChunkCoord(3, 0, WORLD)));
        when(territoryChunkRepository.findAllByRange(WORLD, -2, 4, -3, 3))
                .thenReturn(List.of(new CampementChunk(new ChunkCoord(3, 0, WORLD), otherCampement)));

        ClaimResult result = campementService.claimChunk(OWNER_ID, claimedChunk);

        assertEquals(ClaimResult.TOO_CLOSE, result);
        verify(territoryChunkRepository, never()).save(any());
    }

    @Test
    void unclaimChunk_deletesNothingWhenPlayerHasNoCampement() {
        UnclaimResult result = campementService.unclaimChunk(UUID.randomUUID(), new ChunkCoord(1, 0, WORLD));

        assertEquals(UnclaimResult.TERRITORY_NOT_FOUND, result);
        verify(territoryChunkRepository, never()).deleteById(any());
    }
}
