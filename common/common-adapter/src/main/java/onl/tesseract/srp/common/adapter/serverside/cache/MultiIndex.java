package onl.tesseract.srp.common.adapter.serverside.cache;

import lombok.NonNull;

import java.util.Collection;
import java.util.function.Function;

/**
 * Index secondaire où une clé désigne plusieurs objets (vendeur vers annonces). Une clé n'est
 * mise en cache que depuis une lecture complète en base, puis tenue à jour par les écritures.
 *
 * @param name   nom de l'index, pour les messages et les statistiques
 * @param keysOf clés portées par un objet
 */
public record MultiIndex<K, T>(@NonNull String name, @NonNull Function<T, Collection<K>> keysOf) {

    public static <K, T> MultiIndex<K, T> of(@NonNull String name, @NonNull Function<T, Collection<K>> keysOf) {
        return new MultiIndex<>(name, keysOf);
    }
}
