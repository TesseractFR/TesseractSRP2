package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentBonusValue;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentBonusService;

import java.util.List;
import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/** Nom et infobulle des talents d'un métier pour un joueur. */
public final class TalentDescription {

    private static final int IMPROVEMENT_GAUGE_SIZE = 10;

    private final PlayerId playerId;
    private final Job job;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobTalentBonusService jobTalentBonusService;
    private final CustomItemService customItemService;

    public TalentDescription(PlayerId playerId,
                             Job job,
                             JobPlayerProgressionService jobPlayerProgressionService,
                             JobTalentBonusService jobTalentBonusService,
                             CustomItemService customItemService) {
        this.playerId = playerId;
        this.job = job;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobTalentBonusService = jobTalentBonusService;
        this.customItemService = customItemService;
    }

    public String nameOf(Talent talent) {
        return job.talents().isUnlockTalent(talent)
                ? itemNameOf(talent)
                : itemNameOf(talent) + " : " + JobBonusDescription.nameOf(talent.bonus());
    }

    public Component titleOf(Talent talent, TalentDisplayState state) {
        if (job.talents().isUnlockTalent(talent)) {
            return text(itemNameOf(talent), levelOf(talent).isUnlocked() ? NamedTextColor.GOLD : NamedTextColor.RED);
        }
        return text(JobBonusDescription.nameOf(talent.bonus()), state == TalentDisplayState.LOCKED
                ? NamedTextColor.RED : JobBonusDescription.colorOf(talent.bonus()))
                .append(text(" - " + itemNameOf(talent), NamedTextColor.GRAY));
    }

    public List<Component> describe(Talent talent, TalentDisplayState state) {
        ItemLoreBuilder lore = new ItemLoreBuilder();
        if (!job.talents().isUnlockTalent(talent)) {
            appendBonus(lore, talent, state);
            appendAction(lore.newline(), talent, state);
        } else if (levelOf(talent).isUnlocked()) {
            appendUnlockedItem(lore, talent);
        } else {
            appendLockedItem(lore, talent);
            appendAction(lore.newline(), talent, state);
        }
        return lore.get();
    }

    /** Résume l'avancement du joueur sur un item, pour la barre d'items. */
    public List<Component> summarizeItem(Talent unlockTalent) {
        ItemLoreBuilder lore = new ItemLoreBuilder();
        appendItem(lore, unlockTalent);
        if (levelOf(unlockTalent).isUnlocked()) {
            appendImprovements(lore.newline(), unlockTalent);
        }
        return lore.newline()
                .action()
                .append(text(" Clique pour le voir dans l'arbre", NamedTextColor.YELLOW))
                .get();
    }

    private void appendItem(ItemLoreBuilder lore, Talent unlockTalent) {
        lore.append(levelOf(unlockTalent).isUnlocked()
                ? text("✔ Débloqué", NamedTextColor.GREEN)
                : text("✖ Bloqué", NamedTextColor.RED)).newline(2);
        appendSources(lore, job.sources().findSourcesByMaterial(unlockTalent.item()));
    }

    private void appendLockedItem(ItemLoreBuilder lore, Talent talent) {
        appendItem(lore, talent);
        lore.newline().append(text("Une fois débloqué :", NamedTextColor.GRAY)).newline();
        appendBonusTotal(lore, talent.bonus(), talent.getValue(levelOf(talent).next()));
    }

    private void appendUnlockedItem(ItemLoreBuilder lore, Talent talent) {
        appendItem(lore, talent);
        appendImprovements(lore.newline(), talent);
        lore.newline().append(text("Tes bonus :", NamedTextColor.GRAY)).newline();
        for (Bonus bonus : Bonus.values()) {
            appendBonusTotal(lore, bonus,
                    jobTalentBonusService.getBonusValue(job.jobName(), playerId, talent.item(), bonus));
        }
    }

    private void appendImprovements(ItemLoreBuilder lore, Talent unlockTalent) {
        List<Talent> improvements = job.talents().findImprovementsByItem(unlockTalent.item());
        int level = improvements.stream().mapToInt(talent -> levelOf(talent).value()).sum();
        int maxLevel = improvements.stream().mapToInt(talent -> talent.maxLevel().value()).sum();
        lore.addField(text("Améliorations"),
                JobProgressDescription.gauge(level * IMPROVEMENT_GAUGE_SIZE / maxLevel, IMPROVEMENT_GAUGE_SIZE)
                        .append(text(" " + level + " / " + maxLevel, NamedTextColor.WHITE)));
    }

    private static void appendBonusTotal(ItemLoreBuilder lore, Bonus bonus, TalentBonusValue total) {
        lore.bullet()
                .append(text(" "))
                .addField(text(JobBonusDescription.nameOf(bonus), JobBonusDescription.colorOf(bonus)),
                        text(JobBonusDescription.totalOf(bonus, total),
                                total.value() > 0 ? NamedTextColor.WHITE : NamedTextColor.DARK_GRAY));
    }

    private void appendBonus(ItemLoreBuilder lore, Talent talent, TalentDisplayState state) {
        TalentLevel level = levelOf(talent);
        Component bonus = text(JobBonusDescription.percentageOf(talent.getValue(level)), NamedTextColor.WHITE);
        if (state != TalentDisplayState.MAXED) {
            bonus = bonus.append(text(" → ", NamedTextColor.GRAY))
                    .append(text(JobBonusDescription.percentageOf(talent.getValue(level.next())), NamedTextColor.GREEN));
        }
        if (state == TalentDisplayState.LOCKED) {
            lore.append(text("✖ Bloqué", NamedTextColor.RED)).newline();
        }
        lore.newline()
                .append(text(JobBonusDescription.of(talent.bonus()), NamedTextColor.GRAY))
                .newline(2)
                .addField(text("Niveau"), JobProgressDescription.gauge(level.value(), talent.maxLevel().value())
                        .append(text(" " + level.value() + " / " + talent.maxLevel().value(), NamedTextColor.WHITE)))
                .addField(text("Bonus"), bonus);
    }

    private void appendAction(ItemLoreBuilder lore, Talent talent, TalentDisplayState state) {
        switch (state) {
            case MAXED -> lore.append(text("Niveau maximal atteint", NamedTextColor.GOLD));
            case UPGRADABLE -> {
                appendPrice(lore, talent);
                lore.action().append(text(job.talents().isUnlockTalent(talent)
                        ? " Clique pour débloquer" : " Clique pour améliorer", NamedTextColor.YELLOW));
            }
            case TOO_EXPENSIVE -> {
                appendPrice(lore, talent);
                lore.addField(text("Tu possèdes"), text(JobProgressDescription.pointsOf(jobPlayerProgressionService
                        .getAvailableTalentPoints(playerId, job.jobName()).value()), NamedTextColor.RED));
            }
            case LOCKED -> {
                lore.append(text(talent.parents().size() > 1 ? "Débloque d'abord l'un de ces talents :"
                        : "Débloque d'abord :", NamedTextColor.RED));
                talent.parents().stream()
                        .flatMap(parent -> job.talents().findByName(parent).stream())
                        .forEach(parent -> lore.newline().bullet()
                                .append(text(" " + nameOf(parent), NamedTextColor.WHITE)));
            }
        }
    }

    private void appendPrice(ItemLoreBuilder lore, Talent talent) {
        int price = jobPlayerProgressionService.getTalentCost(playerId, job.jobName(), talent).value();
        lore.addField(text("Prix"), text(JobProgressDescription.pointsOf(price), NamedTextColor.GOLD));
    }

    private static void appendSources(ItemLoreBuilder lore, List<Source> sources) {
        lore.append(text("Comment l'obtenir :", NamedTextColor.GRAY)).newline();
        for (SourceType type : sources.stream().map(Source::type).distinct().toList()) {
            List<Component> names = sources.stream()
                    .filter(source -> source.type() == type)
                    .map(TalentDescription::sourceName)
                    .toList();
            lore.bullet().addField(text(actionName(type)),
                    Component.join(JoinConfiguration.commas(true), names).color(NamedTextColor.WHITE));
        }
        lore.append(text("Seulement en monde ressource", NamedTextColor.DARK_GRAY)).newline();
    }

    private static String actionName(SourceType type) {
        return switch (type) {
            case BLOCK -> "Casser";
            case KILL -> "Tuer";
            case SHEAR -> "Tondre";
            case FISH -> "Pêcher";
        };
    }

    private static Component sourceName(Source source) {
        return switch (source.type()) {
            case BLOCK -> translatedName("block", source);
            case KILL, SHEAR, FISH -> translatedName("entity", source);
        };
    }

    private static Component translatedName(String category, Source source) {
        String name = source.name().value().toLowerCase();
        // Sans nom de repli, la ligne serait coupée d'après la longueur de la clé
        return Component.translatable(category + ".minecraft." + name, name.replace('_', ' '));
    }

    private TalentLevel levelOf(Talent talent) {
        return jobPlayerProgressionService.getTalentLevel(playerId, job.jobName(), talent.name());
    }

    private String itemNameOf(Talent talent) {
        MaterialName item = new MaterialName(talent.item().value());
        return Optional.ofNullable(customItemService.getCustomMaterial(item))
                .map(material -> material.displayName().value())
                .orElse(item.value());
    }
}
