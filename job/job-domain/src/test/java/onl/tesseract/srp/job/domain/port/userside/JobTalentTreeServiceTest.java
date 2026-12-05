package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talenttree.CellType;
import onl.tesseract.srp.job.domain.model.talenttree.RootCell;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;
import onl.tesseract.srp.job.domain.port.serverside.JobTalentTreeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobTalentTreeServiceTest {

    private static final JobName JOB_NAME = new JobName("mineur");

    private JobTalentTreeRepository talentTreeRepository;
    private JobTalentTreeService service;

    @BeforeEach
    void setUp() {
        talentTreeRepository = mock(JobTalentTreeRepository.class);
        service = new JobTalentTreeService(talentTreeRepository);
    }

    @Test
    void findTalentTree_returnsTreeOfJob() {
        // given
        TalentTree tree = new TalentTree(new CellType[][]{{new RootCell()}});
        when(talentTreeRepository.findTalentTree(JOB_NAME)).thenReturn(Optional.of(tree));

        // when
        Optional<TalentTree> found = service.findTalentTree(JOB_NAME);

        // then
        assertEquals(Optional.of(tree), found);
    }

    @Test
    void findTalentTree_returnsEmptyWhenJobHasNoTree() {
        // given
        when(talentTreeRepository.findTalentTree(JOB_NAME)).thenReturn(Optional.empty());

        // when
        Optional<TalentTree> found = service.findTalentTree(JOB_NAME);

        // then
        assertTrue(found.isEmpty());
    }
}
