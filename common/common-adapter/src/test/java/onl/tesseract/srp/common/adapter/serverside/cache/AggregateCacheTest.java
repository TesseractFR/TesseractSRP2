package onl.tesseract.srp.common.adapter.serverside.cache;

import lombok.Getter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AggregateCacheTest {

    /**
     * Agrégat mutable de test : une équipe et ses membres.
     */
    static final class Team {
        @Getter
        private final int id;
        private final Set<String> members;

        Team(int id, Set<String> members) {
            this.id = id;
            this.members = new HashSet<>(members);
        }

        Team copy() {
            return new Team(id, members);
        }

        Set<String> getMembers() {
            return Set.copyOf(members);
        }

        void join(String member) {
            members.add(member);
        }

        void leave(String member) {
            members.remove(member);
        }
    }

    /**
     * Agrégat immuable de test : une annonce et son vendeur.
     */
    record Listing(int id, String seller) {
    }

    private static final UniqueIndex<String, Team> TEAM_BY_MEMBER = UniqueIndex.of("byMember", Team::getMembers);
    private static final MultiIndex<String, Listing> LISTINGS_BY_SELLER = MultiIndex.of("bySeller", listing -> List.of(listing.seller()));

    private final Map<Integer, Team> teamDatabase = new HashMap<>();
    private final Map<Integer, Listing> listingDatabase = new HashMap<>();
    private final AtomicInteger databaseReads = new AtomicInteger();

    @AfterEach
    void clearTransaction() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    private AggregateCache<Integer, Team> teamCache() {
        return AggregateCache.<Integer, Team>builder("team")
                .identifiedBy(Team::getId)
                .uniqueIndex(TEAM_BY_MEMBER)
                .build();
    }

    private AggregateCache<Integer, Listing> listingCache() {
        return AggregateCache.<Integer, Listing>builder("listing")
                .identifiedBy(Listing::id)
                .multiIndex(LISTINGS_BY_SELLER)
                .build();
    }

    private Optional<Team> loadTeam(int id) {
        databaseReads.incrementAndGet();
        return Optional.ofNullable(teamDatabase.get(id)).map(Team::copy);
    }

    private Optional<Team> loadTeamByMember(String member) {
        databaseReads.incrementAndGet();
        return teamDatabase.values().stream()
                .filter(team -> team.getMembers().contains(member))
                .findFirst()
                .map(Team::copy);
    }

    private List<Listing> loadListingsBySeller(String seller) {
        databaseReads.incrementAndGet();
        return listingDatabase.values().stream().filter(listing -> listing.seller().equals(seller)).toList();
    }

    private void saveTeam(AggregateCache<Integer, Team> cache, Team team) {
        teamDatabase.put(team.getId(), team.copy());
        cache.put(team);
    }

    private void saveListing(AggregateCache<Integer, Listing> cache, Listing listing) {
        listingDatabase.put(listing.id(), listing);
        cache.put(listing);
    }

    @Test
    void find_readsDatabaseOnlyOnce() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));

        cache.find(1, this::loadTeam);
        Optional<Team> team = cache.find(1, this::loadTeam);

        assertTrue(team.isPresent());
        assertEquals(1, databaseReads.get());
    }

    @Test
    void find_cachesAbsence() {
        AggregateCache<Integer, Team> cache = teamCache();

        cache.find(1, this::loadTeam);
        Optional<Team> team = cache.find(1, this::loadTeam);

        assertTrue(team.isEmpty());
        assertEquals(1, databaseReads.get());
    }

    @Test
    void find_returnsSameInstance() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));

        Team first = cache.find(1, this::loadTeam).orElseThrow();
        Team second = cache.find(1, this::loadTeam).orElseThrow();

        assertSame(first, second);
    }

    @Test
    void findAll_loadsOnlyMissingIdsInOneCall() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));
        teamDatabase.put(2, new Team(2, Set.of("bob")));
        cache.find(1, this::loadTeam);
        databaseReads.set(0);
        Set<Collection<Integer>> requestedIds = new HashSet<>();
        Function<Collection<Integer>, Collection<Team>> bulkLoader = ids -> {
            databaseReads.incrementAndGet();
            requestedIds.add(Set.copyOf(ids));
            return ids.stream().map(teamDatabase::get).filter(team -> team != null).map(Team::copy).toList();
        };

        List<Team> teams = cache.findAll(List.of(1, 2, 3), bulkLoader);

        assertEquals(List.of(1, 2), teams.stream().map(Team::getId).toList());
        assertEquals(1, databaseReads.get());
        assertEquals(Set.of(Set.of(2, 3)), requestedIds);
    }

    @Test
    void findAll_cachesAbsenceOfMissingIds() {
        AggregateCache<Integer, Team> cache = teamCache();
        Function<Collection<Integer>, Collection<Team>> bulkLoader = ids -> {
            databaseReads.incrementAndGet();
            return List.of();
        };

        cache.findAll(List.of(3), bulkLoader);
        Optional<Team> team = cache.find(3, this::loadTeam);

        assertTrue(team.isEmpty());
        assertEquals(1, databaseReads.get());
    }

    @Test
    void findByIndex_readsDatabaseOnlyOnce() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));

        cache.findByIndex(TEAM_BY_MEMBER, "alice", this::loadTeamByMember);
        Optional<Team> team = cache.findByIndex(TEAM_BY_MEMBER, "alice", this::loadTeamByMember);

        assertEquals(Optional.of(1), team.map(Team::getId));
        assertEquals(1, databaseReads.get());
    }

    @Test
    void findByIndex_feedsMainCache() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));

        cache.findByIndex(TEAM_BY_MEMBER, "alice", this::loadTeamByMember);
        cache.find(1, this::loadTeam);

        assertEquals(1, databaseReads.get());
    }

    @Test
    void findByIndex_cachesAbsence() {
        AggregateCache<Integer, Team> cache = teamCache();

        cache.findByIndex(TEAM_BY_MEMBER, "alice", this::loadTeamByMember);
        Optional<Team> team = cache.findByIndex(TEAM_BY_MEMBER, "alice", this::loadTeamByMember);

        assertTrue(team.isEmpty());
        assertEquals(1, databaseReads.get());
    }

    @Test
    void findByIndex_afterJoinSaved_findsTeamWithoutDatabase() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));
        cache.findByIndex(TEAM_BY_MEMBER, "bob", this::loadTeamByMember);
        Team team = cache.find(1, this::loadTeam).orElseThrow();
        databaseReads.set(0);

        team.join("bob");
        saveTeam(cache, team);
        Optional<Team> bobTeam = cache.findByIndex(TEAM_BY_MEMBER, "bob", this::loadTeamByMember);

        assertEquals(Optional.of(1), bobTeam.map(Team::getId));
        assertEquals(0, databaseReads.get());
    }

    @Test
    void findByIndex_afterLeaveSaved_returnsEmpty() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice", "bob")));
        Team team = cache.findByIndex(TEAM_BY_MEMBER, "bob", this::loadTeamByMember).orElseThrow();

        team.leave("bob");
        saveTeam(cache, team);
        Optional<Team> bobTeam = cache.findByIndex(TEAM_BY_MEMBER, "bob", this::loadTeamByMember);

        assertTrue(bobTeam.isEmpty());
    }

    @Test
    void findByIndex_keepsCachedInstance() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));
        Team cachedTeam = cache.find(1, this::loadTeam).orElseThrow();

        Team teamByMember = cache.findByIndex(TEAM_BY_MEMBER, "alice", this::loadTeamByMember).orElseThrow();

        assertSame(cachedTeam, teamByMember);
    }

    @Test
    void findByIndex_withSaveDuringDatabaseRead_keepsSavedEntry() {
        AggregateCache<Integer, Team> cache = teamCache();
        Function<String, Optional<Team>> loaderOutdatedBySave = member -> {
            saveTeam(cache, new Team(1, Set.of(member)));
            return Optional.empty();
        };

        cache.findByIndex(TEAM_BY_MEMBER, "bob", loaderOutdatedBySave);
        Optional<Team> bobTeam = cache.findByIndex(TEAM_BY_MEMBER, "bob", this::loadTeamByMember);

        assertEquals(Optional.of(1), bobTeam.map(Team::getId));
    }

    @Test
    void findByIndex_withUndeclaredIndex_throwsException() {
        AggregateCache<Integer, Team> cache = teamCache();
        UniqueIndex<String, Team> undeclaredIndex = UniqueIndex.of("undeclared", Team::getMembers);

        assertThrows(IllegalArgumentException.class,
                () -> cache.findByIndex(undeclaredIndex, "alice", this::loadTeamByMember));
    }

    @Test
    void findAllByIndex_readsDatabaseOnlyOnce() {
        AggregateCache<Integer, Listing> cache = listingCache();
        listingDatabase.put(1, new Listing(1, "alice"));
        listingDatabase.put(2, new Listing(2, "alice"));

        cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller);
        List<Listing> listings = cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller);

        assertEquals(2, listings.size());
        assertEquals(1, databaseReads.get());
    }

    @Test
    void findAllByIndex_afterPut_containsNewValue() {
        AggregateCache<Integer, Listing> cache = listingCache();
        listingDatabase.put(1, new Listing(1, "alice"));
        cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller);

        saveListing(cache, new Listing(2, "alice"));
        List<Listing> listings = cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller);

        assertEquals(Set.of(1, 2), Set.copyOf(listings.stream().map(Listing::id).toList()));
        assertEquals(1, databaseReads.get());
    }

    @Test
    void findAllByIndex_afterEvict_doesNotContainValue() {
        AggregateCache<Integer, Listing> cache = listingCache();
        listingDatabase.put(1, new Listing(1, "alice"));
        listingDatabase.put(2, new Listing(2, "alice"));
        cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller);

        listingDatabase.remove(1);
        cache.evict(1);
        List<Listing> listings = cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller);

        assertEquals(List.of(new Listing(2, "alice")), listings);
    }

    @Test
    void findAllByIndex_afterKeyChange_movesValueToNewKey() {
        AggregateCache<Integer, Listing> cache = listingCache();
        listingDatabase.put(1, new Listing(1, "alice"));
        cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller);
        cache.findAllByIndex(LISTINGS_BY_SELLER, "bob", this::loadListingsBySeller);

        saveListing(cache, new Listing(1, "bob"));

        assertTrue(cache.findAllByIndex(LISTINGS_BY_SELLER, "alice", this::loadListingsBySeller).isEmpty());
        assertEquals(List.of(new Listing(1, "bob")),
                cache.findAllByIndex(LISTINGS_BY_SELLER, "bob", this::loadListingsBySeller));
        assertEquals(2, databaseReads.get());
    }

    @Test
    void putAllLoadedMarkingMissingAbsent_cachesAbsenceOfMissingIds() {
        AggregateCache<Integer, Listing> cache = listingCache();

        cache.putAllLoadedMarkingMissingAbsent(List.of(1, 2), List.of(new Listing(1, "alice")));

        assertEquals(Optional.of(new Listing(1, "alice")), cache.find(1, id -> Optional.empty()));
        assertTrue(cache.find(2, id -> Optional.of(new Listing(2, "bob"))).isEmpty());
    }

    @Test
    void putAllLoadedMarkingMissingAbsent_keepsPresentValues() {
        AggregateCache<Integer, Listing> cache = listingCache();
        cache.put(new Listing(2, "alice"));

        cache.putAllLoadedMarkingMissingAbsent(List.of(1, 2), List.of());

        assertEquals(Optional.of(new Listing(2, "alice")), cache.find(2, id -> Optional.empty()));
    }

    @Test
    void putAllLoaded_keepsCachedInstance() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));
        Team cachedTeam = cache.find(1, this::loadTeam).orElseThrow();

        cache.putAllLoaded(List.of(new Team(1, Set.of("alice"))));

        assertSame(cachedTeam, cache.find(1, this::loadTeam).orElseThrow());
    }

    @Test
    void evict_removesValue() {
        AggregateCache<Integer, Team> cache = teamCache();
        saveTeam(cache, new Team(1, Set.of("alice")));

        teamDatabase.remove(1);
        cache.evict(1);

        assertTrue(cache.find(1, this::loadTeam).isEmpty());
        assertTrue(cache.findByIndex(TEAM_BY_MEMBER, "alice", this::loadTeamByMember).isEmpty());
    }

    @Test
    void put_inTransaction_isVisibleOnlyAfterCommit() {
        AggregateCache<Integer, Listing> cache = listingCache();
        cache.put(new Listing(1, "alice"));
        TransactionSynchronizationManager.initSynchronization();

        cache.put(new Listing(1, "bob"));
        Optional<Listing> beforeCommit = cache.find(1, id -> Optional.of(new Listing(1, "database")));
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        Optional<Listing> afterCommit = cache.find(1, id -> Optional.of(new Listing(1, "database")));

        assertEquals(Optional.of(new Listing(1, "database")), beforeCommit);
        assertEquals(Optional.of(new Listing(1, "bob")), afterCommit);
    }

    @Test
    void put_inRolledBackTransaction_leavesEntryEmpty() {
        AggregateCache<Integer, Listing> cache = listingCache();
        cache.put(new Listing(1, "alice"));
        TransactionSynchronizationManager.initSynchronization();

        cache.put(new Listing(1, "bob"));
        TransactionSynchronizationManager.clearSynchronization();
        Optional<Listing> listing = cache.find(1, id -> Optional.of(new Listing(1, "database")));

        assertEquals(Optional.of(new Listing(1, "database")), listing);
    }

    @Test
    void invalidateAll_forcesDatabaseRead() {
        AggregateCache<Integer, Team> cache = teamCache();
        teamDatabase.put(1, new Team(1, Set.of("alice")));
        cache.find(1, this::loadTeam);

        cache.invalidateAll();
        cache.find(1, this::loadTeam);

        assertEquals(2, databaseReads.get());
    }

    @Test
    void put_withNullValue_throwsException() {
        AggregateCache<Integer, Team> cache = teamCache();

        assertThrows(NullPointerException.class, () -> cache.put(null));
    }

    @Test
    void build_withoutIdentifier_throwsException() {
        AggregateCache.Builder<Integer, Team> builder = AggregateCache.builder("team");

        assertThrows(IllegalStateException.class, builder::build);
    }
}
