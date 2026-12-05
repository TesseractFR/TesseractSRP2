package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.JobProgressionCurve;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.exception.JobNotFoundException;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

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
    private static final Job JOB = new Job(JOB_NAME, new Job.JobDisplayName("Mineur"),
            new JobProgressionCurve(new JobExperience(100), new JobLevel(50)),
            List.of(), Talents.of(List.of()), new Sources(Map.of()));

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
}
