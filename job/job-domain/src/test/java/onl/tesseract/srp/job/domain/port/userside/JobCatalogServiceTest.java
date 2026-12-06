package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobItem;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.exception.JobNotFoundException;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobCatalogServiceTest {

    private static final JobName JOB_NAME = new JobName("mineur");
    private static final Material IRON = new Material("POUSSIERE_DE_FER");
    private static final Source IRON_ORE = new Source(new Material("IRON_ORE"), SourceType.BLOCK);
    private static final Talent IRON_UNLOCK = new Talent(new TalentName("IRON_UNLOCK"), Bonus.LOOT_CHANCE, IRON, 1,
            List.of(TalentPoints.ONE), List.of(0.025), Set.of());
    private static final Job JOB = new Job(JOB_NAME, new Job.JobDisplayName("Mineur"),
            List.of(new JobItem(IRON, new JobExperience(1))), Talents.of(List.of(IRON_UNLOCK)),
            new Sources(Map.of(IRON_ORE, List.of(IRON))));

    private JobRepository jobRepository;
    private JobCatalogService service;

    @BeforeEach
    void setUp() {
        jobRepository = mock(JobRepository.class);
        service = new JobCatalogService(jobRepository);
    }

    @Test
    void findAllJobs_readsRepositoryOnlyOnceEvenWhenNoJobIsDefined() {
        // given
        when(jobRepository.findAll()).thenReturn(List.of());

        // when
        List<Job> firstCall = service.findAllJobs();
        List<Job> secondCall = service.findAllJobs();

        // then
        assertTrue(firstCall.isEmpty());
        assertTrue(secondCall.isEmpty());
        verify(jobRepository, times(1)).findAll();
    }

    @Test
    void getJob_returnsLoadedJob() {
        // given
        when(jobRepository.findAll()).thenReturn(List.of(JOB));

        // when
        Job found = service.getJob(JOB_NAME);

        // then
        assertSame(JOB, found);
    }

    @Test
    void getJob_throwsWhenJobIsUnknown() {
        // given
        when(jobRepository.findAll()).thenReturn(List.of(JOB));
        JobName unknownJob = new JobName("bucheron");

        // when
        JobNotFoundException exception = assertThrows(JobNotFoundException.class, () -> service.getJob(unknownJob));

        // then
        assertEquals(unknownJob, exception.getJobName());
    }

    @Test
    void findJobBySource_returnsJobExploitingSourceOrEmpty() {
        // given
        when(jobRepository.findAll()).thenReturn(List.of(JOB));
        Source unknownSource = new Source(new Material("OAK_LOG"), SourceType.BLOCK);

        // when / then
        assertEquals(Optional.of(JOB), service.findJobBySource(IRON_ORE));
        assertTrue(service.findJobBySource(unknownSource).isEmpty());
    }

    @Test
    void findAllJobs_retriesWhenRepositoryReadingFails() {
        // given
        when(jobRepository.findAll())
                .thenThrow(new UncheckedIOException("Lecture impossible", new IOException()))
                .thenReturn(List.of(JOB));

        // when
        assertThrows(UncheckedIOException.class, () -> service.findAllJobs());
        List<Job> jobs = service.findAllJobs();

        // then
        assertEquals(List.of(JOB), jobs);
        verify(jobRepository, times(2)).findAll();
    }
}
