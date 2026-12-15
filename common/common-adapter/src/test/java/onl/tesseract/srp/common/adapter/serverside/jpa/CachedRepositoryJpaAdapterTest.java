package onl.tesseract.srp.common.adapter.serverside.jpa;

import lombok.Getter;
import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CachedRepositoryJpaAdapterTest {

    record Item(int id, String name) {
    }

    record ItemEntity(String id, String name) {
    }

    @Getter
    static final class ItemNotFoundException extends RuntimeException {

        private final int itemId;

        ItemNotFoundException(int itemId) {
            super("Item not found: " + itemId);
            this.itemId = itemId;
        }
    }

    static final class ItemRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Item, Integer, ItemEntity, String> {

        ItemRepositoryJpaAdapter(JpaRepository<ItemEntity, String> jpaRepository) {
            super(jpaRepository, AggregateCache.<Integer, Item>builder("item").identifiedBy(Item::id).build());
        }

        @Override
        protected String toEntityId(Integer id) {
            return "item-" + id;
        }

        @Override
        protected Item toDomain(ItemEntity entity) {
            return new Item(Integer.parseInt(entity.id().substring("item-".length())), entity.name());
        }

        @Override
        protected ItemEntity toEntity(Item item) {
            return new ItemEntity(toEntityId(item.id()), item.name());
        }

        @Override
        protected RuntimeException notFound(Integer id) {
            return new ItemNotFoundException(id);
        }
    }

    @SuppressWarnings("unchecked")
    private final JpaRepository<ItemEntity, String> jpaRepository = mock(JpaRepository.class);
    private final ItemRepositoryJpaAdapter adapter = new ItemRepositoryJpaAdapter(jpaRepository);

    @Test
    void findById_readsDatabaseOnlyOnce() {
        when(jpaRepository.findById("item-1")).thenReturn(Optional.of(new ItemEntity("item-1", "sword")));

        adapter.findById(1);
        Optional<Item> item = adapter.findById(1);

        assertEquals(Optional.of(new Item(1, "sword")), item);
        verify(jpaRepository, times(1)).findById("item-1");
    }

    @Test
    void findById_withUnknownId_returnsEmpty() {
        when(jpaRepository.findById("item-1")).thenReturn(Optional.empty());

        assertTrue(adapter.findById(1).isEmpty());
    }

    @Test
    void getById_withUnknownId_throwsModuleException() {
        when(jpaRepository.findById("item-1")).thenReturn(Optional.empty());

        ItemNotFoundException exception = assertThrows(ItemNotFoundException.class, () -> adapter.getById(1));

        assertEquals(1, exception.getItemId());
    }

    @Test
    void save_writesEntityAndServesItFromCache() {
        Item item = new Item(1, "sword");

        Item saved = adapter.save(item);
        Item read = adapter.getById(1);

        assertSame(item, saved);
        assertSame(item, read);
        verify(jpaRepository).save(new ItemEntity("item-1", "sword"));
        verify(jpaRepository, times(0)).findById(any());
    }

    @Test
    void deleteById_deletesEntityAndEvictsCache() {
        adapter.save(new Item(1, "sword"));
        when(jpaRepository.findById("item-1")).thenReturn(Optional.empty());

        adapter.deleteById(1);

        verify(jpaRepository).deleteById("item-1");
        assertTrue(adapter.findById(1).isEmpty());
    }
}
