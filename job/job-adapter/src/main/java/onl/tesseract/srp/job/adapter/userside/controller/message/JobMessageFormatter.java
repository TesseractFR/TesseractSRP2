package onl.tesseract.srp.job.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.exception.JobException;
import onl.tesseract.srp.job.domain.model.exception.JobNotFoundException;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentLockedException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotFoundException;
import onl.tesseract.srp.job.domain.model.talent.Talent;

import static onl.tesseract.srp.common.adapter.SrpChatFormats.STAFF_CHAT_ERROR;
import static onl.tesseract.srp.common.adapter.SrpChatFormats.STAFF_CHAT_SUCCESS;
import static onl.tesseract.srp.job.adapter.userside.controller.message.JobChatFormats.JOB_CHAT_ERROR;
import static onl.tesseract.srp.job.adapter.userside.controller.message.JobChatFormats.JOB_CHAT_SUCCESS;

/** Formate les messages de métier affichés aux joueurs et au staff, dont la traduction des refus métier. */
@org.springframework.stereotype.Component
public class JobMessageFormatter {

    // ---- Chat du module

    public Component formatTalentPurchased(Talent talent, int talentLevel) {
        return success(talent.maxLevel() == 1
                ? "Talent " + talent.name().value() + " acquis."
                : "Talent " + talent.name().value() + " acquis au niveau " + talentLevel + "/" + talent.maxLevel() + ".");
    }

    public Component formatTalentTreeNotFound() {
        return error("L'arbre de talents de ce métier est introuvable. Préviens le staff.");
    }

    public Component formatTalentTreeUnreadable() {
        return error("L'arbre de talents de ce métier est illisible. Préviens le staff.");
    }

    /** Traduit un refus métier en message de chat. Le switch est exhaustif grâce à la hiérarchie scellée. */
    public Component formatRefusal(JobException exception) {
        return switch (exception) {
            case JobNotFoundException refusal -> error("Le métier " + refusal.getJobName().value() + " n'existe pas.");
            case TalentNotFoundException ignored -> error("Ce talent n'existe plus dans ce métier.");
            case TalentLockedException ignored -> error("Acquiers d'abord les talents qui mènent à celui-ci.");
            case TalentMaxLevelReachedException ignored -> error("Tu as déjà ce talent à son niveau maximal.");
            case NotEnoughTalentPointsException refusal -> error("Ce talent coûte " + points(refusal.getPrice().value())
                    + ", il te reste " + points(refusal.getAvailablePoints().value()) + ".");
        };
    }

    // ---- Staff

    public Component formatStaffExperienceGiven(String targetName, Job job, long amount, PlayerJobProgression progression) {
        return STAFF_CHAT_SUCCESS.append(Component.text("Opération effectuée - " + amount + " XP de "
                + job.jobDisplayName().value() + " donnés à " + targetName + " : niveau " + progression.getLevel().value()
                + ", " + progression.getExperience().value() + " XP, " + points(progression.getAvailableTalentPoints().value())
                + " disponible(s)."));
    }

    public Component formatStaffInvalidAmount() {
        return STAFF_CHAT_ERROR.append(Component.text("Le montant doit être strictement positif."));
    }

    // ---- Mise en forme

    private static String points(int count) {
        return count + (count > 1 ? " points" : " point");
    }

    private static Component error(String text) {
        return JOB_CHAT_ERROR.append(Component.text(text));
    }

    private static Component success(String text) {
        return JOB_CHAT_SUCCESS.append(Component.text(text));
    }
}
