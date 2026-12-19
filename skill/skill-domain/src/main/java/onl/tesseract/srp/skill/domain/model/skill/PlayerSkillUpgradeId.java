package onl.tesseract.srp.skill.domain.model.skill;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;

/**
 * Identifiant des améliorations d'un joueur dans un skill.
 *
 * @param playerId  le joueur
 * @param skillName le skill
 */
public record PlayerSkillUpgradeId(@NonNull PlayerId playerId, @NonNull SkillName skillName) {
}
