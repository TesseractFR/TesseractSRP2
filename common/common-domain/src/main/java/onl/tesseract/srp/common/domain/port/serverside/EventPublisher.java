package onl.tesseract.srp.common.domain.port.serverside;

/**
 * Port générique, commun à tous les domaines, pour publier un événement du domaine.
 * L'implémentation, dans un adapter, transmet l'événement au bus d'événements.
 */
public interface EventPublisher {

    /**
     * Publie un événement du domaine auprès de tous ses écouteurs.
     * La publication est synchrone : les écouteurs ont réagi quand la méthode rend la main.
     * Une exception levée par un écouteur remonte à l'appelant.
     *
     * @param event événement à publier, non null
     */
    void publish(Object event);
}
