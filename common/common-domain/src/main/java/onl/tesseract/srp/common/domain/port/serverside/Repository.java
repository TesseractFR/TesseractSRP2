package onl.tesseract.srp.common.domain.port.serverside;

import java.util.Optional;

/**
 * Port de persistance de base d'un agrégat : lecture par identifiant, enregistrement et suppression.
 * Le repository d'un agrégat étend ce port et y ajoute ses propres requêtes.
 *
 * @param <T>  agrégat
 * @param <ID> identifiant de l'agrégat
 */
public interface Repository<T, ID> {

    /**
     * Cherche un agrégat par identifiant.
     *
     * @return l'agrégat, ou {@link Optional#empty()} s'il n'existe pas
     */
    Optional<T> findById(ID id);

    /**
     * Lit un agrégat qui doit exister.
     *
     * @return l'agrégat, jamais vide
     * @throws RuntimeException une exception métier propre au module si l'agrégat n'existe pas
     */
    T getById(ID id);

    /**
     * Enregistre l'agrégat, qu'il soit nouveau ou déjà connu.
     *
     * @return l'agrégat enregistré
     */
    T save(T aggregate);

    /**
     * Supprime l'agrégat. Ne fait rien s'il n'existe pas.
     */
    void deleteById(ID id);
}
