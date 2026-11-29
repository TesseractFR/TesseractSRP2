package onl.tesseract.srp.common.domain.port.serverside;

/** Planifie des tâches répétées sur le serveur. */
public interface TaskSchedulerPort {

    /**
     * Lance une tâche répétée jusqu'à ce qu'elle soit arrêtée.
     *
     * @param initialDelayTicks délai avant la première exécution, en ticks ; 0 pour l'exécuter au prochain tick
     * @param periodTicks       intervalle entre deux exécutions, en ticks
     * @param task              tâche à exécuter
     * @return un objet qui permet d'arrêter la tâche, jamais null
     */
    Cancellable runTimer(long initialDelayTicks, long periodTicks, Runnable task);

    /** Tâche planifiée que l'on peut arrêter. */
    interface Cancellable {

        /** Arrête la tâche : elle ne sera plus exécutée. Sans effet si elle est déjà arrêtée. */
        void cancel();
    }
}
