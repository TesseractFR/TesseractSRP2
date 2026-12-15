package onl.tesseract.srp.common.adapter.serverside.jpa;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.domain.port.serverside.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Base des adapters JPA d'un {@link Repository}, avec un {@link AggregateCache} devant la base.
 * Elle implémente les lectures par identifiant, l'enregistrement et la suppression ; l'adapter
 * d'un agrégat fournit les conversions entre domaine et entité, et ajoute ses propres requêtes :
 * <pre>{@code
 * public class GuildRepositoryJpaAdapter
 *         extends CachedRepositoryJpaAdapter<Guild, UUID, GuildEntity, UUID>
 *         implements GuildRepository { ... }
 * }</pre>
 * Les méthodes de base héritées implémentent celles du port de l'agrégat, qui étend {@link Repository}.
 * <p>
 * Les agrégats en cache sont partagés : toute modification doit être suivie d'un {@link #save}.
 *
 * @param <T>   agrégat
 * @param <ID>  identifiant de l'agrégat dans le domaine
 * @param <E>   entité JPA
 * @param <EID> identifiant de l'entité JPA
 */
@Getter(AccessLevel.PROTECTED)
public abstract class CachedRepositoryJpaAdapter<T, ID, E, EID> implements Repository<T, ID> {

    private final JpaRepository<E, EID> jpaRepository;
    private final AggregateCache<ID, T> cache;

    protected CachedRepositoryJpaAdapter(@NonNull JpaRepository<E, EID> jpaRepository,
                                         @NonNull AggregateCache<ID, T> cache) {
        this.jpaRepository = jpaRepository;
        this.cache = cache;
    }

    /**
     * Lit l'agrégat dans le cache, sinon en base. L'absence est mise en cache.
     */
    @Override
    public Optional<T> findById(@NonNull ID id) {
        return cache.find(id, this::loadById);
    }

    /**
     * @throws RuntimeException l'exception de {@link #notFound}, si l'agrégat n'existe pas
     */
    @Override
    public T getById(@NonNull ID id) {
        return findById(id).orElseThrow(() -> notFound(id));
    }

    /**
     * Enregistre l'agrégat en base puis le place dans le cache. Renvoie la même instance.
     */
    @Override
    public T save(@NonNull T aggregate) {
        jpaRepository.save(toEntity(aggregate));
        cache.put(aggregate);
        return aggregate;
    }

    /**
     * Supprime l'agrégat en base puis le retire du cache.
     */
    @Override
    public void deleteById(@NonNull ID id) {
        jpaRepository.deleteById(toEntityId(id));
        cache.evict(id);
    }

    /**
     * Lecture en base appelée quand l'agrégat n'est pas en cache. À redéfinir si l'agrégat se lit
     * avec d'autres tables (chunks d'un territoire).
     */
    protected Optional<T> loadById(ID id) {
        return jpaRepository.findById(toEntityId(id)).map(this::toDomain);
    }

    /**
     * Exception métier levée par {@link #getById} quand l'agrégat n'existe pas.
     */
    protected abstract RuntimeException notFound(ID id);

    protected abstract EID toEntityId(ID id);

    protected abstract T toDomain(E entity);

    protected abstract E toEntity(T aggregate);
}
