package onl.tesseract.srp.controller.scoreboard;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.player.domain.port.userside.SrpPlayerProfileService;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/** Informations du joueur : grade, monnaies, guilde et progression vers le grade suivant. */
@org.springframework.stereotype.Component
public class PlayerScoreboardPage implements ScoreboardPage {

    private final SrpPlayerProfileService srpPlayerProfileService;
    private final GuildService guildService;

    public PlayerScoreboardPage(SrpPlayerProfileService srpPlayerProfileService, GuildService guildService) {
        this.srpPlayerProfileService = srpPlayerProfileService;
        this.guildService = guildService;
    }

    @Override
    public Component getTitle() {
        return Component.text("TESSERACT", NamedTextColor.GOLD, TextDecoration.BOLD);
    }

    @Override
    public List<Component> buildLines(Player player) {
        SrpPlayer profile = srpPlayerProfileService.getPlayer(new PlayerId(player.getUniqueId()));
        String guildName = Optional.ofNullable(guildService.getGuildByMember(player.getUniqueId()))
                .map(Guild::getName)
                .orElse("Aucune");
        Stream<Component> information = Stream.of(
                buildField("Grade", profile.getRank().toString()),
                buildField("Lys", formatAmount(profile.getMoney())),
                buildField("Illumination", formatAmount(profile.getIlluminationPoints())),
                buildField("Guilde", guildName),
                Component.empty());
        return Stream.concat(information, buildRankProgress(profile)).toList();
    }

    private Stream<Component> buildRankProgress(SrpPlayer profile) {
        return Optional.ofNullable(profile.getRank().next())
                .map(nextRank -> Stream.of(
                        buildField("Prochain grade", nextRank.toString()),
                        buildCost(profile.getMoney(), nextRank)))
                .orElseGet(() -> Stream.of(Component.text("Grade maximum", NamedTextColor.GREEN)));
    }

    private static Component buildCost(int money, PlayerRank nextRank) {
        NamedTextColor color = money >= nextRank.getCost() ? NamedTextColor.GREEN : NamedTextColor.GRAY;
        return Component.text(formatAmount(money) + " / " + formatAmount(nextRank.getCost()) + " lys", color);
    }

    private static Component buildField(String label, String value) {
        return Component.text(label + " : ", NamedTextColor.GRAY)
                .append(Component.text(value, NamedTextColor.WHITE));
    }

    /** Sépare les milliers par une espace simple : celle du format français standard dépend de la police du client. */
    private static String formatAmount(int amount) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.FRANCE);
        symbols.setGroupingSeparator(' ');
        return new DecimalFormat("#,##0", symbols).format(amount);
    }
}
