package onl.tesseract.srp.skill.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.skill.domain.model.skill.PlayerSkillUpgradeId;

/**
 * Aucune amélioration n'est enregistrée pour ce joueur dans ce skill.
 */
@Getter
public class PlayerSkillUpgradeNotFoundException extends RuntimeException {

    private final PlayerSkillUpgradeId upgradeId;

    public PlayerSkillUpgradeNotFoundException(PlayerSkillUpgradeId upgradeId) {
        super("Player skill upgrade not found: " + upgradeId);
        this.upgradeId = upgradeId;
    }
}
