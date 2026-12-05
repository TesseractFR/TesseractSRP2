package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Talent d'un arbre de métier : un effet sur un objet, acheté niveau par niveau avec des points de talent.
 *
 * @param name     identifiant du talent, unique dans son métier
 * @param bonus    effet du talent
 * @param item     objet visé par l'effet
 * @param maxLevel niveau maximal, au moins 1 ; exactement 1 pour {@link Bonus#UNLOCK}
 * @param prices   prix de chaque niveau, du niveau 1 au niveau maximal
 * @param values   valeur de l'effet à chaque niveau, du niveau 1 au niveau maximal ; vide pour {@link Bonus#UNLOCK},
 *                 qui n'a pas de valeur
 * @param parents  talents à posséder (au moins au niveau 1) avant d'acheter celui-ci
 */
public record Talent(TalentName name,
                     Bonus bonus,
                     Material item,
                     int maxLevel,
                     List<TalentPoints> prices,
                     List<Double> values,
                     Set<TalentName> parents) {

    /**
     * @throws InvalidJobConfigurationException si le niveau maximal est inférieur à 1, si le nombre de prix ou de
     *                                          valeurs ne correspond pas au niveau maximal, si un talent
     *                                          {@link Bonus#UNLOCK} a plus d'un niveau ou des valeurs, ou si une
     *                                          valeur est négative
     */
    public Talent {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(bonus, "bonus");
        Objects.requireNonNull(item, "item");
        prices = List.copyOf(prices);
        values = List.copyOf(values);
        parents = Set.copyOf(parents);
        if (maxLevel < 1) {
            throw invalid(name, "le niveau maximal doit valoir au moins 1 (" + maxLevel + ")");
        }
        if (prices.size() != maxLevel) {
            throw invalid(name, prices.size() + " prix pour " + maxLevel + " niveau(x)");
        }
        if (bonus == Bonus.UNLOCK) {
            if (maxLevel != 1) {
                throw invalid(name, "un talent UNLOCK n'a qu'un niveau (" + maxLevel + ")");
            }
            if (!values.isEmpty()) {
                throw invalid(name, "un talent UNLOCK n'a pas de valeur");
            }
        } else if (values.size() != maxLevel) {
            throw invalid(name, values.size() + " valeur(s) pour " + maxLevel + " niveau(x)");
        }
        if (values.stream().anyMatch(value -> value < 0)) {
            throw invalid(name, "une valeur est négative " + values);
        }
    }

    /**
     * Donne la valeur de l'effet à un niveau. Un niveau au-delà du niveau maximal, possible si la configuration
     * a réduit le talent après l'achat, compte comme le niveau maximal.
     *
     * @param level le niveau du joueur dans ce talent
     * @return la valeur de l'effet ; 0 au niveau 0 et pour un talent {@link Bonus#UNLOCK}
     */
    public double getValue(int level) {
        if (level <= 0 || values.isEmpty()) {
            return 0.0;
        }
        return values.get(Math.min(level, maxLevel) - 1);
    }

    /**
     * Cherche le prix d'un niveau de ce talent.
     *
     * @param level le niveau visé
     * @return le prix de ce niveau, ou vide si le niveau n'existe pas (au-delà du niveau maximal, ou inférieur à 1)
     */
    public Optional<TalentPoints> findPriceForLevel(int level) {
        if (level < 1 || level > maxLevel) {
            return Optional.empty();
        }
        return Optional.of(prices.get(level - 1));
    }

    private static InvalidJobConfigurationException invalid(TalentName name, String reason) {
        return new InvalidJobConfigurationException("Talent " + name.value() + " : " + reason);
    }
}
