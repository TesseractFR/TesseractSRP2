package onl.tesseract.srp.common.adapter.serverside.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.Getter;
import lombok.NonNull;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Cache d'un agrégat persisté, utilisé par composition dans l'adapter qui implémente le repository.
 * <ul>
 *     <li>lecture par identifiant, en lot ou par index secondaire, avec mise en cache de l'absence ;
 *     les lectures propres à l'adapter (par zone) alimentent le cache par {@link #putAllLoaded} ;</li>
 *     <li>écriture traversante : l'adapter appelle {@link #put} après un {@code save} et {@link #evict}
 *     après un {@code delete}. Dans une transaction Spring, l'entrée est retirée tout de suite et la
 *     nouvelle valeur posée après le commit ; un rollback laisse l'entrée vide ;</li>
 *     <li>index secondaires déclarés au {@link Builder}, tenus à jour à chaque écriture et vérifiés à
 *     chaque lecture : une entrée d'index qui ne correspond plus à l'objet est retirée et relue ;</li>
 * </ul>
 * Les objets en cache sont partagés : tous les appelants reçoivent la même instance. Toute
 * modification d'un objet lu doit donc être suivie d'un {@code save}, sinon le cache reste faux
 * jusqu'à expiration.
 * <p>
 * Hypothèse : toutes les écritures sur l'agrégat passent par l'adapter qui porte ce cache. Une
 * modification faite hors du plugin demande un {@link #invalidateAll()}.
 *
 * @param <ID> identifiant de l'agrégat
 * @param <T>  agrégat
 */
public final class AggregateCache<ID, T> {

    /**
     * Taille maximale d'un index, en multiple de la taille du cache principal : un objet peut porter
     * plusieurs clés (une guilde et tous ses membres).
     */
    private static final long INDEX_SIZE_FACTOR = 10;

    @Getter
    private final String name;
    private final Function<T, ID> idOf;
    private final Cache<ID, CacheEntry<T>> entries;
    private final Map<UniqueIndex<?, T>, Cache<Object, CacheEntry<ID>>> uniqueIndexes;
    private final Map<MultiIndex<?, T>, Cache<Object, Set<ID>>> multiIndexes;

    private AggregateCache(Builder<ID, T> builder) {
        this.name = builder.name;
        this.idOf = builder.idOf;
        this.entries = builder.newCache(builder.maximumSize);
        Map<UniqueIndex<?, T>, Cache<Object, CacheEntry<ID>>> uniqueIndexCaches = new LinkedHashMap<>();
        builder.uniqueIndexes.forEach(index -> uniqueIndexCaches.put(index, builder.newCache(builder.maximumSize * INDEX_SIZE_FACTOR)));
        this.uniqueIndexes = Map.copyOf(uniqueIndexCaches);
        Map<MultiIndex<?, T>, Cache<Object, Set<ID>>> multiIndexCaches = new LinkedHashMap<>();
        builder.multiIndexes.forEach(index -> multiIndexCaches.put(index, builder.newCache(builder.maximumSize * INDEX_SIZE_FACTOR)));
        this.multiIndexes = Map.copyOf(multiIndexCaches);
    }

    public static <ID, T> Builder<ID, T> builder(@NonNull String name) {
        return new Builder<>(name);
    }

    /**
     * Lit un objet par identifiant : depuis le cache, sinon depuis le loader. L'absence est mise en cache.
     *
     * @param loader lecture en base ; ne doit pas relire ce même cache
     * @return l'objet, vide s'il n'existe pas
     */
    public Optional<T> find(@NonNull ID id, @NonNull Function<ID, Optional<T>> loader) {
        CacheEntry<T> entry = entries.get(id, missingId -> loader.apply(missingId)
                .map(CacheEntry::present)
                .orElseGet(CacheEntry::absent));
        return entry.value();
    }

    /**
     * Lit plusieurs objets : seuls les identifiants absents du cache partent en base, en un seul appel
     * du loader. Les identifiants que le loader ne renvoie pas sont mis en cache comme absents.
     *
     * @param bulkLoader lecture en base des identifiants manquants
     * @return les objets trouvés, dans l'ordre des identifiants demandés
     */
    public List<T> findAll(@NonNull Collection<ID> ids,
                           @NonNull Function<Collection<ID>, Collection<T>> bulkLoader) {
        Map<ID, CacheEntry<T>> foundEntries = entries.getAll(ids, missingIds -> {
            Map<ID, CacheEntry<T>> loadedEntries = new HashMap<>();
            bulkLoader.apply(Set.copyOf(missingIds))
                    .forEach(value -> loadedEntries.put(idOf.apply(value), CacheEntry.present(value)));
            missingIds.forEach(missingId -> loadedEntries.putIfAbsent(missingId, CacheEntry.absent()));
            return loadedEntries;
        });
        return ids.stream()
                .distinct()
                .map(foundEntries::get)
                .filter(Objects::nonNull)
                .flatMap(entry -> entry.value().stream())
                .toList();
    }

    /**
     * Lit un objet par une clé d'index unique. L'objet trouvé par le loader ne remplace pas celui
     * déjà en cache sous le même identifiant. L'absence est mise en cache.
     *
     * @param loader lecture en base par la clé ; peut passer par {@link #find} pour réutiliser le cache
     * @return l'objet qui porte la clé, vide s'il n'existe pas
     * @throws IllegalArgumentException si l'index n'a pas été déclaré au builder
     */
    public <K> Optional<T> findByIndex(@NonNull UniqueIndex<K, T> index, @NonNull K key,
                                     @NonNull Function<K, Optional<T>> loader) {
        Cache<Object, CacheEntry<ID>> idsByKey = uniqueIndexCache(index);
        CacheEntry<ID> idEntry = idsByKey.getIfPresent(key);
        if (idEntry instanceof CacheEntry.Absent<ID>) {
            return Optional.empty();
        }
        if (idEntry instanceof CacheEntry.Present<ID>(ID id)) {
            Optional<T> cachedValue = findCachedValue(id).filter(value -> index.keysOf().apply(value).contains(key));
            if (cachedValue.isPresent()) {
                return cachedValue;
            }
            idsByKey.asMap().remove(key, idEntry);
        }
        Optional<T> loadedValue = loader.apply(key).map(this::storeKeepingCachedValue);
        // putIfAbsent : un put concurrent, plus récent que la lecture en base, garde la main.
        idsByKey.asMap().putIfAbsent(key, loadedValue
                .map(value -> CacheEntry.present(idOf.apply(value)))
                .orElseGet(CacheEntry::absent));
        return loadedValue;
    }

    /**
     * Lit tous les objets qui portent une clé d'index multiple. La liste n'est servie depuis le cache
     * que si elle vient d'une lecture complète et que tous ses objets sont encore en cache ; sinon elle
     * est relue en entier. Les objets déjà en cache ne sont pas remplacés par ceux du loader.
     *
     * @param loader lecture en base de tous les objets qui portent la clé
     * @return les objets qui portent la clé, liste vide si aucun
     * @throws IllegalArgumentException si l'index n'a pas été déclaré au builder
     */
    public <K> List<T> findAllByIndex(@NonNull MultiIndex<K, T> index, @NonNull K key,
                                      @NonNull Function<K, Collection<T>> loader) {
        Cache<Object, Set<ID>> idsByKey = multiIndexCache(index);
        return Optional.ofNullable(idsByKey.getIfPresent(key))
                .flatMap(ids -> findCachedValuesWithKey(index, key, ids))
                .orElseGet(() -> loadByIndex(idsByKey, key, loader))
                .stream()
                .toList();
    }

    /**
     * Place un objet enregistré dans le cache et met ses index à jour. À appeler après le
     * {@code save} en base. Dans une transaction, l'objet n'est posé qu'après le commit.
     */
    public void put(@NonNull T value) {
        ID id = idOf.apply(value);
        runAfterCommit(id, () -> store(id, CacheEntry.present(value)));
    }

    /**
     * Place dans le cache les objets d'une lecture en lot faite par l'adapter (requête par zone, par
     * critère). Un objet déjà présent dans le cache est gardé : il est au moins aussi récent que la
     * lecture, et son instance est peut-être référencée ailleurs.
     */
    public void putAllLoaded(@NonNull Collection<T> loadedValues) {
        loadedValues.forEach(this::storeKeepingCachedValue);
    }

    /**
     * Comme {@link #putAllLoaded}, et marque absents les identifiants demandés que la base n'a pas
     * renvoyés (chunks libres d'une zone), sauf s'ils sont présents dans le cache.
     */
    public void putAllLoadedMarkingMissingAbsent(@NonNull Collection<ID> requestedIds,
                                                 @NonNull Collection<T> loadedValues) {
        putAllLoaded(loadedValues);
        Set<ID> loadedIds = loadedValues.stream().map(idOf).collect(Collectors.toSet());
        requestedIds.stream()
                .filter(id -> !loadedIds.contains(id))
                .forEach(id -> entries.asMap().putIfAbsent(id, CacheEntry.absent()));
    }

    /**
     * Retire un objet du cache et de ses index. À appeler après le {@code delete} en base.
     */
    public void evict(@NonNull ID id) {
        runAfterCommit(id, () -> remove(id));
    }

    /**
     * Vide le cache et ses index, par exemple après une suppression en masse en base.
     */
    public void invalidateAll() {
        entries.invalidateAll();
        uniqueIndexes.values().forEach(Cache::invalidateAll);
        multiIndexes.values().forEach(Cache::invalidateAll);
    }

    private Optional<T> findCachedValue(ID id) {
        return Optional.ofNullable(entries.getIfPresent(id)).flatMap(CacheEntry::value);
    }

    /**
     * Valeurs en cache qui portent encore la clé. Les identifiants dont l'objet a perdu la clé sont
     * retirés de l'index. Vide si un objet n'est plus en cache : la liste doit alors être relue.
     */
    private <K> Optional<List<T>> findCachedValuesWithKey(MultiIndex<K, T> index, K key, Set<ID> ids) {
        List<T> values = new ArrayList<>();
        for (ID id : List.copyOf(ids)) {
            CacheEntry<T> entry = entries.getIfPresent(id);
            if (entry == null) {
                return Optional.empty();
            }
            Optional<T> valueWithKey = entry.value().filter(value -> index.keysOf().apply(value).contains(key));
            valueWithKey.ifPresentOrElse(values::add, () -> ids.remove(id));
        }
        return Optional.of(values);
    }

    /**
     * Relit en base tous les objets qui portent la clé et met la liste complète en cache.
     *
     * @return les valeurs stockées dans le cache
     */
    private <K> List<T> loadByIndex(Cache<Object, Set<ID>> idsByKey, K key, Function<K, Collection<T>> loader) {
        List<T> loadedValues = loader.apply(key).stream().map(this::storeKeepingCachedValue).toList();
        Set<ID> loadedIds = ConcurrentHashMap.newKeySet();
        loadedValues.forEach(value -> loadedIds.add(idOf.apply(value)));
        idsByKey.put(key, loadedIds);
        return loadedValues;
    }

    /**
     * Place un objet lu en base, sauf si le cache en a déjà une version présente, qui est gardée :
     * elle peut être plus récente, et son instance est peut-être référencée ailleurs.
     *
     * @return la valeur stockée dans le cache
     */
    private T storeKeepingCachedValue(T loadedValue) {
        ID id = idOf.apply(loadedValue);
        CacheEntry<T> storedEntry = entries.asMap().compute(id, (key, currentEntry) ->
                currentEntry instanceof CacheEntry.Present<T> ? currentEntry : CacheEntry.present(loadedValue));
        if (storedEntry instanceof CacheEntry.Present<T>(T storedValue)) {
            return storedValue;
        }
        throw new IllegalStateException("Cache entry " + id + " of " + name + " should be present");
    }

    private void store(ID id, CacheEntry<T> entry) {
        CacheEntry<T> previousEntry = entries.asMap().put(id, entry);
        reindex(id, previousEntry, entry);
    }

    private void remove(ID id) {
        CacheEntry<T> previousEntry = entries.asMap().remove(id);
        reindex(id, previousEntry, CacheEntry.absent());
    }

    /**
     * Retire des index les clés que l'objet a perdues et y ajoute celles qu'il porte. Un index multiple
     * n'est complété que pour les clés déjà en cache, qui viennent d'une lecture complète.
     *
     * @param previousEntry entrée remplacée, {@code null} si l'objet n'était pas en cache
     */
    private void reindex(ID id, CacheEntry<T> previousEntry, CacheEntry<T> currentEntry) {
        CacheEntry<ID> idEntry = CacheEntry.present(id);
        uniqueIndexes.forEach((index, idsByKey) -> {
            Set<?> previousKeys = keysOf(index.keysOf(), previousEntry);
            Set<?> currentKeys = keysOf(index.keysOf(), currentEntry);
            previousKeys.stream()
                    .filter(key -> !currentKeys.contains(key))
                    .forEach(key -> idsByKey.asMap().remove(key, idEntry));
            currentKeys.forEach(key -> idsByKey.put(key, idEntry));
        });
        multiIndexes.forEach((index, idsByKey) -> {
            Set<?> previousKeys = keysOf(index.keysOf(), previousEntry);
            Set<?> currentKeys = keysOf(index.keysOf(), currentEntry);
            previousKeys.stream()
                    .filter(key -> !currentKeys.contains(key))
                    .forEach(key -> idsByKey.asMap().computeIfPresent(key, (ignoredKey, ids) -> {
                        ids.remove(id);
                        return ids;
                    }));
            currentKeys.forEach(key -> idsByKey.asMap().computeIfPresent(key, (ignoredKey, ids) -> {
                ids.add(id);
                return ids;
            }));
        });
    }

    private Set<?> keysOf(Function<T, ? extends Collection<?>> keysOf, CacheEntry<T> entry) {
        if (entry instanceof CacheEntry.Present<T>(T value)) {
            return Set.copyOf(keysOf.apply(value));
        }
        return Set.of();
    }

    /**
     * Exécute l'écriture dans le cache tout de suite, ou après le commit si une transaction Spring est
     * active. Dans ce cas l'entrée est retirée immédiatement, pour qu'aucune lecture ne serve l'ancienne
     * valeur, et reste vide en cas de rollback.
     */
    private void runAfterCommit(ID id, Runnable cacheWrite) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            cacheWrite.run();
            return;
        }
        remove(id);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                cacheWrite.run();
            }
        });
    }

    private Cache<Object, CacheEntry<ID>> uniqueIndexCache(UniqueIndex<?, T> index) {
        Cache<Object, CacheEntry<ID>> idsByKey = uniqueIndexes.get(index);
        if (idsByKey == null) {
            throw new IllegalArgumentException("Index " + index.name() + " is not declared on cache " + name);
        }
        return idsByKey;
    }

    private Cache<Object, Set<ID>> multiIndexCache(MultiIndex<?, T> index) {
        Cache<Object, Set<ID>> idsByKey = multiIndexes.get(index);
        if (idsByKey == null) {
            throw new IllegalArgumentException("Index " + index.name() + " is not declared on cache " + name);
        }
        return idsByKey;
    }

    /**
     * Déclaration d'un {@link AggregateCache}. L'identifiant est obligatoire ; par défaut 1000 entrées,
     * retirées après 10 minutes sans accès.
     */
    public static final class Builder<ID, T> {

        private final String name;
        private Function<T, ID> idOf;
        private long maximumSize = 1_000;
        private Duration expireAfterAccess = Duration.ofMinutes(10);
        private final List<UniqueIndex<?, T>> uniqueIndexes = new ArrayList<>();
        private final List<MultiIndex<?, T>> multiIndexes = new ArrayList<>();

        private Builder(@NonNull String name) {
            this.name = name;
        }

        public Builder<ID, T> identifiedBy(@NonNull Function<T, ID> idOf) {
            this.idOf = idOf;
            return this;
        }

        public Builder<ID, T> maximumSize(long maximumSize) {
            if (maximumSize <= 0) {
                throw new IllegalArgumentException("maximumSize must be positive, got " + maximumSize);
            }
            this.maximumSize = maximumSize;
            return this;
        }

        public Builder<ID, T> expireAfterAccess(@NonNull Duration expireAfterAccess) {
            if (expireAfterAccess.isNegative() || expireAfterAccess.isZero()) {
                throw new IllegalArgumentException("expireAfterAccess must be positive, got " + expireAfterAccess);
            }
            this.expireAfterAccess = expireAfterAccess;
            return this;
        }

        public Builder<ID, T> uniqueIndex(@NonNull UniqueIndex<?, T> index) {
            uniqueIndexes.add(index);
            return this;
        }

        public Builder<ID, T> multiIndex(@NonNull MultiIndex<?, T> index) {
            multiIndexes.add(index);
            return this;
        }

        /**
         * Crée le cache.
         *
         * @throws IllegalStateException si l'identifiant manque
         */
        public AggregateCache<ID, T> build() {
            if (idOf == null) {
                throw new IllegalStateException("Cache " + name + " needs identifiedBy");
            }
            return new AggregateCache<>(this);
        }

        private <K, V> Cache<K, V> newCache(long size) {
            return Caffeine.newBuilder()
                    .maximumSize(size)
                    .expireAfterAccess(expireAfterAccess)
                    .build();
        }
    }
}
