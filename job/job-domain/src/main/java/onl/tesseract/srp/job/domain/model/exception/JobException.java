package onl.tesseract.srp.job.domain.model.exception;

/**
 * Racine des refus métier du module job. La hiérarchie est scellée pour que les adapters
 * qui traduisent ces exceptions en message soient forcés par le compilateur de traiter chaque cas.
 */
public abstract sealed class JobException extends RuntimeException
        permits TalentMaxLevelReachedException,
        TalentNotAccessibleException,
        NotEnoughTalentPointsException {

    protected JobException(String message) {
        super(message);
    }
}
