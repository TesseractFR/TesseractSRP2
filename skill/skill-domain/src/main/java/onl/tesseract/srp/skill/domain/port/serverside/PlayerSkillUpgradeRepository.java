package onl.tesseract.srp.skill.domain.port.serverside;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.skill.domain.model.skill.PlayerSkillUpgrade;
import onl.tesseract.srp.skill.domain.model.skill.PlayerSkillUpgradeId;

/**
 * Persistance des améliorations des joueurs dans leurs skills. {@link #findById} renvoie vide pour un joueur
 * qui n'a encore rien amélioré dans le skill.
 */
public interface PlayerSkillUpgradeRepository extends Repository<PlayerSkillUpgrade, PlayerSkillUpgradeId> {
}
