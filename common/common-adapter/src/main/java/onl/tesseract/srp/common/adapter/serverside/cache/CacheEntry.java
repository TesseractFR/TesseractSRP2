package onl.tesseract.srp.common.adapter.serverside.cache;

import lombok.NonNull;

import java.util.Optional;

/**
 * Entrée d'un cache : une valeur présente, ou l'absence mise en cache (« ce joueur n'a pas de guilde »).
 * Remplace le {@code null} des caches Spring.
 */
sealed interface CacheEntry<T> permits CacheEntry.Present, CacheEntry.Absent {

    static <T> CacheEntry<T> present(T content) {
        return new Present<>(content);
    }

    static <T> CacheEntry<T> absent() {
        return new Absent<>();
    }

    Optional<T> value();

    record Present<T>(@NonNull T content) implements CacheEntry<T> {

        @Override
        public Optional<T> value() {
            return Optional.of(content);
        }
    }

    record Absent<T>() implements CacheEntry<T> {

        @Override
        public Optional<T> value() {
            return Optional.empty();
        }
    }
}
