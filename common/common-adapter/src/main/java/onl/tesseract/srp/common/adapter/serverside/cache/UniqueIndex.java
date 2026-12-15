package onl.tesseract.srp.common.adapter.serverside.cache;

import lombok.NonNull;

import java.util.Collection;
import java.util.function.Function;

/**
 * Index secondaire où une clé désigne au plus un objet (membre vers guilde, nom vers guilde).
 * Un objet peut porter plusieurs clés (tous les membres de la guilde).
 *
 * @param name   nom de l'index, pour les messages et les statistiques
 * @param keysOf clés portées par un objet
 */
public record UniqueIndex<K, T>(@NonNull String name, @NonNull Function<T, Collection<K>> keysOf) {

    public static <K, T> UniqueIndex<K, T> of(@NonNull String name, @NonNull Function<T, Collection<K>> keysOf) {
        return new UniqueIndex<>(name, keysOf);
    }
}
