package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.Material;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record Talents(Map<TalentName, Talent> value){

    public Talents()
    {
        this(new HashMap<>());
    }

    public void add(TalentName talentName, Talent talent) {
        value.put(talentName, talent);
    }

    /**
     * Cherche un talent par son nom.
     *
     * @param talentName le nom du talent
     * @return le talent, ou vide s'il n'est pas défini pour ce métier
     */
    public Optional<Talent> findByName(TalentName talentName) {
        return Optional.ofNullable(value.get(talentName));
    }

    /**
     * Indique si un talent débloque son item, c'est-à-dire s'il est le premier talent de chance de butin de l'item :
     * aucun de ses parents ne porte sur le même item.
     *
     * @param talent un talent de ce métier
     * @return {@code true} si l'item ne peut pas être obtenu sans ce talent
     */
    public boolean isUnlockTalent(Talent talent) {
        return talent.bonus() == Bonus.LOOT_CHANCE
                && talent.parents().stream()
                        .flatMap(parent -> findByName(parent).stream())
                        .noneMatch(parent -> parent.item().equals(talent.item()));
    }

    public List<Talent> findUnlockTalents() {
        return value.values().stream().filter(this::isUnlockTalent).toList();
    }

    /** Donne les talents qui portent sur un item, sauf celui qui le débloque. */
    public List<Talent> findImprovementsByItem(Material item) {
        return value.values().stream()
                .filter(talent -> talent.item().equals(item) && !isUnlockTalent(talent))
                .toList();
    }

    public List<Talent> findAllByItemAndBonus(Material item, Bonus bonus) {
        return value.values()
                .stream()
                .filter(talent ->
                        talent.item().equals(item) && talent.bonus().equals(bonus))
                .toList();
    }
}