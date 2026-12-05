package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Ensemble non modifiable des talents d'un métier, indexés par nom.
 *
 * @param value les talents, chacun rangé sous son propre nom
 */
public record Talents(Map<TalentName, Talent> value) {

    public Talents {
        value.forEach((talentName, talent) -> {
            if (!talentName.equals(talent.name())) {
                throw new InvalidJobConfigurationException(
                        "Talent " + talent.name().value() + " rangé sous le nom " + talentName.value());
            }
        });
        value = Map.copyOf(value);
    }

    /**
     * Construit l'ensemble à partir d'une liste de talents.
     *
     * @param talents les talents
     * @return l'ensemble des talents
     * @throws InvalidJobConfigurationException si deux talents portent le même nom
     */
    public static Talents of(Collection<Talent> talents) {
        return new Talents(talents.stream().collect(Collectors.toMap(Talent::name, Function.identity(),
                (first, _) -> {
                    throw new InvalidJobConfigurationException("Talent " + first.name().value() + " déclaré deux fois");
                })));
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
     * Liste les talents qui portent un effet donné sur un objet.
     *
     * @param item  l'objet visé
     * @param bonus l'effet
     * @return les talents correspondants, liste vide s'il n'y en a aucun
     */
    public List<Talent> findAllByItemAndBonus(Material item, Bonus bonus) {
        return value.values()
                .stream()
                .filter(talent -> talent.item().equals(item) && talent.bonus() == bonus)
                .toList();
    }

    /**
     * Cherche le talent qui débloque un objet. Un métier valide en a au plus un par objet.
     *
     * @param item l'objet
     * @return le talent {@link Bonus#UNLOCK} de l'objet, ou vide si l'objet est disponible sans talent
     */
    public Optional<Talent> findUnlockTalent(Material item) {
        return findAllByItemAndBonus(item, Bonus.UNLOCK).stream().findFirst();
    }

    /**
     * Liste tous les talents.
     *
     * @return les talents, liste vide si le métier n'en a aucun
     */
    public List<Talent> findAll() {
        return List.copyOf(value.values());
    }
}
