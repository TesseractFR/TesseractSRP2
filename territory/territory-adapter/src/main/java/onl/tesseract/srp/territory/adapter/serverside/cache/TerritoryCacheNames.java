package onl.tesseract.srp.territory.adapter.serverside.cache;

/**
 * Noms des caches Spring utilisés par la persistance des territoires.
 */
public final class TerritoryCacheNames {

    /**
     * Chunk stocké en base, par coordonnée. L'absence de chunk est mise en cache aussi.
     */
    public static final String CHUNK = "territoryChunk";

    /**
     * Guilde reconstituée, par identifiant.
     */
    public static final String GUILD = "guild";

    /**
     * Campement reconstitué, par identifiant du propriétaire.
     */
    public static final String CAMPEMENT = "campement";

    /**
     * Identifiant de la guilde d'un joueur, par identifiant du joueur. L'absence de guilde est mise en cache aussi.
     */
    public static final String GUILD_ID_BY_MEMBER = "guildIdByMember";

    private TerritoryCacheNames() {
    }
}
