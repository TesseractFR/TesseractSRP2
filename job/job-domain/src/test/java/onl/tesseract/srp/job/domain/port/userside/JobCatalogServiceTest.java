package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.Products;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobCatalogServiceTest {

    private static final Source IRON_ORE = new Source(new SourceName("IRON_ORE"), SourceType.BLOCK);
    private static final Source OAK_LOG = new Source(new SourceName("OAK_LOG"), SourceType.BLOCK);

    private Job miner;
    private Job smith;
    private JobCatalogService service;

    @BeforeEach
    void setUp() {
        miner = job("mineur", IRON_ORE);
        smith = job("forgeron", IRON_ORE);
        JobRepository jobRepository = mock(JobRepository.class);
        when(jobRepository.findAll()).thenReturn(List.of(miner, smith, job("bucheron", OAK_LOG)));
        service = new JobCatalogService(jobRepository);
    }

    private static Job job(String name, Source source) {
        Material output = new Material("ITEM_" + name.toUpperCase(), new XPAmount(1));
        return Job.builder()
                .jobName(new JobName(name))
                .jobDisplayName(new Job.JobDisplayName(name))
                .icon(new MaterialName("STONE"))
                .talents(new Talents())
                .sources(new Sources(Map.of(source, List.of(output))))
                .products(new Products(Set.of(output)))
                .build();
    }

    @Test
    void findJobsBySource_givesEveryJobSharingTheSource() {
        assertEquals(Set.of(miner, smith), Set.copyOf(service.findJobsBySource(IRON_ORE)));
    }

    @Test
    void findJobsBySource_givesEmptyListForUnknownSource() {
        assertTrue(service.findJobsBySource(new Source(new SourceName("STONE"), SourceType.BLOCK)).isEmpty());
    }
}
