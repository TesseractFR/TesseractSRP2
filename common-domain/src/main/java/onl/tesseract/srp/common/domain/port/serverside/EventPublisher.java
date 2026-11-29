package onl.tesseract.srp.common.domain.port.serverside;

/**
 * Port générique, commun à tous les domaines, pour publier un événement du domaine.
 * L'implémentation, dans un adapter, transmet l'événement au bus d'événements.
 */
public interface EventPublisher {

    /**
     * Publie un événement du domaine.
     *
     * @param event événement à publier
     */
    void publish(Object event);
}
