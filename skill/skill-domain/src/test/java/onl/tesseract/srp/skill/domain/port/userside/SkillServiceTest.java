package onl.tesseract.srp.skill.domain.port.userside;

import onl.tesseract.srp.skill.domain.model.skill.Skill;
import onl.tesseract.srp.skill.domain.model.skill.SkillName;
import onl.tesseract.srp.skill.domain.model.skill.SkillStructureName;
import onl.tesseract.srp.skill.domain.port.serverside.SkillConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SkillServiceTest {
    private SkillConfigRepository skillConfigRepository;
    private SkillService skillService;

    @BeforeEach
    void setUp() {
        skillConfigRepository = mock(SkillConfigRepository.class);
        skillService = new SkillService(skillConfigRepository);
    }

    @Test
    void findAllSkills_returnsEveryConfiguredSkill() {
        // given
        Skill forge = new Skill(new SkillName("Forge"), new SkillStructureName("forge"), Map.of());
        when(skillConfigRepository.getSkills()).thenReturn(Map.of("forge", forge));

        // when
        List<Skill> skills = skillService.findAllSkills();

        // then
        assertEquals(List.of(forge), skills);
    }

    @Test
    void findAllSkills_returnsEmptyListWhenNoSkillIsConfigured() {
        // given
        when(skillConfigRepository.getSkills()).thenReturn(Map.of());

        // when
        List<Skill> skills = skillService.findAllSkills();

        // then
        assertTrue(skills.isEmpty());
    }
}
