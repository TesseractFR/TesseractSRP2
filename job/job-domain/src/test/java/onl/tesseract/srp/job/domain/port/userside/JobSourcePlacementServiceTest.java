package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.world.SrpWorld;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobSourcePlacementServiceTest {

    private static final WorldName RESOURCE_WORLD = SrpWorld.Anterra.getBukkitName();
    private static final Source OAK_LOG = new Source(new SourceName("OAK_LOG"), SourceType.BLOCK);
    private static final Source TORCH = new Source(new SourceName("TORCH"), SourceType.BLOCK);

    private JobSourcePlacementService service;

    @BeforeEach
    void setUp() {
        JobCatalogService jobCatalogService = mock(JobCatalogService.class);
        when(jobCatalogService.findJobsBySource(OAK_LOG)).thenReturn(List.of(mock(Job.class)));
        when(jobCatalogService.findJobsBySource(TORCH)).thenReturn(List.of());
        service = new JobSourcePlacementService(jobCatalogService);
    }

    @ParameterizedTest
    @EnumSource(SrpWorld.class)
    void canPlace_refusesJobSourceOnlyInResourceWorlds(SrpWorld world) {
        // when / then
        assertEquals(!world.isResourceWorld(), service.canPlace(OAK_LOG, world.getBukkitName(), false));
    }

    @Test
    void canPlace_acceptsJobSourceOutsideSrpWorlds() {
        // when / then
        assertTrue(service.canPlace(OAK_LOG, new WorldName("world"), false));
    }

    @Test
    void canPlace_acceptsBlockThatIsNotAJobSource() {
        // when / then
        assertTrue(service.canPlace(TORCH, RESOURCE_WORLD, false));
    }

    @Test
    void canPlace_acceptsCropInResourceWorld() {
        // when / then
        assertTrue(service.canPlace(OAK_LOG, RESOURCE_WORLD, true));
    }
}
