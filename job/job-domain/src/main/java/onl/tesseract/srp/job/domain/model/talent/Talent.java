package onl.tesseract.srp.job.domain.model.talent;

import lombok.Builder;
import onl.tesseract.srp.job.domain.model.Material;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Builder
public record Talent(TalentName name,
                     TalentLevel maxLevel,
                     Bonus bonus,
                     Set<TalentName> parents,
                     Map<TalentLevel, TalentPoints> pricePerLevel,
                     Material item,
                     Map<TalentLevel,TalentBonusValue> values
                     ) {

    /**
     * Vérifie qu'un prix et une valeur sont définis pour chaque niveau du talent, du niveau 1 au niveau maximal.
     *
     * @throws IllegalArgumentException si le nombre de prix ou de valeurs ne correspond pas au niveau maximal
     */
    public Talent {
        if (pricePerLevel.size() != maxLevel.value()) {
            throw new IllegalArgumentException("Le talent " + name.value() + " définit " + pricePerLevel.size()
                    + " prix pour un niveau maximal de " + maxLevel.value());
        }
        if (values.size() != maxLevel.value()) {
            throw new IllegalArgumentException("Le talent " + name.value() + " définit " + values.size()
                    + " valeurs pour un niveau maximal de " + maxLevel.value());
        }
    }

    public TalentBonusValue getValue(TalentLevel level) {
        if(!level.isUnlocked())return TalentBonusValue.ZERO;
        return values.get(level);
    }

    /**
     * Donne le prix en points de talent d'un niveau de ce talent.
     *
     * @param level le niveau visé
     * @return le prix de ce niveau
     * @throws IllegalStateException si le niveau dépasse le niveau maximal du talent
     */
    public TalentPoints getPriceForLevel(TalentLevel level) {
        if (level.isGreaterThan(maxLevel)) {
            throw new IllegalStateException("Pas d'amélioration possible");
        }
        return pricePerLevel.get(level);
    }
}
