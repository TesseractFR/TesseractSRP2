package onl.tesseract.srp.controller.scoreboard;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.player.domain.port.userside.SrpPlayerProfileService;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerScoreboardPageTest {

    private static final UUID PLAYER_UUID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private SrpPlayerProfileService srpPlayerProfileService;
    private GuildService guildService;
    private Player player;
    private PlayerScoreboardPage page;

    @BeforeEach
    void setUp() {
        srpPlayerProfileService = mock(SrpPlayerProfileService.class);
        guildService = mock(GuildService.class);
        player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(PLAYER_UUID);
        page = new PlayerScoreboardPage(srpPlayerProfileService, guildService);
    }

    @Test
    void buildLines_showsProfileGuildAndNextRank() {
        givenProfile(PlayerRank.Aventurier, 1250, 12);
        Guild guild = mock(Guild.class);
        when(guild.getName()).thenReturn("Les Bâtisseurs");
        when(guildService.getGuildByMember(PLAYER_UUID)).thenReturn(guild);

        assertEquals(List.of(
                "Grade : Aventurier",
                "Lys : 1 250",
                "Illumination : 12",
                "Guilde : Les Bâtisseurs",
                "",
                "Prochain grade : Noble",
                "1 250 / 10 000 lys"), buildPlainLines());
    }

    @Test
    void buildLines_showsNoGuildWhenPlayerHasNone() {
        givenProfile(PlayerRank.Survivant, 0, 0);

        assertEquals("Guilde : Aucune", buildPlainLines().get(3));
    }

    @Test
    void buildLines_showsMaximumRankWhenThereIsNoNextRank() {
        givenProfile(PlayerRank.Empereur, 2_000_000, 0);

        List<String> lines = buildPlainLines();

        assertEquals("Lys : 2 000 000", lines.get(1));
        assertEquals("Grade maximum", lines.getLast());
        assertEquals(6, lines.size());
    }

    private void givenProfile(PlayerRank rank, int money, int illuminationPoints) {
        PlayerId playerId = new PlayerId(PLAYER_UUID);
        when(srpPlayerProfileService.getPlayer(playerId))
                .thenReturn(new SrpPlayer(playerId, rank, money, rank.getTitle().getId(), illuminationPoints));
    }

    private List<String> buildPlainLines() {
        return page.buildLines(player).stream()
                .map(PlainTextComponentSerializer.plainText()::serialize)
                .toList();
    }
}
