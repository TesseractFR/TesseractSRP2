package onl.tesseract.srp.job.domain.model.exception;

/**
 * La définition d'un métier est incohérente : talent mal formé, parent inconnu, talent jamais achetable,
 * objet non déclaré… Il s'agit d'une erreur de configuration et non d'un refus fait au joueur :
 * elle n'appartient donc pas à la hiérarchie {@link JobException}.
 */
public final class InvalidJobConfigurationException extends RuntimeException {

    public InvalidJobConfigurationException(String message) {
        super(message);
    }
}
