package onl.tesseract.srp.commission.domain.port.userside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardPart;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardManagementNotAllowedException;
import onl.tesseract.srp.commission.domain.port.serverside.GuildMembershipPort;
import onl.tesseract.srp.common.domain.model.PlayerId;

import java.util.List;
import java.util.Optional;

/**
 * Relie un joueur à la guilde propriétaire d'un tableau : ce qu'il y voit selon qu'il en est membre ou non,
 * s'il peut le gérer, et qui sont les membres à prévenir de ce que le tableau rapporte à la guilde.
 */
public class CommissionBoardAccessService {
    private final GuildMembershipPort guildMembershipPort;

    public CommissionBoardAccessService(GuildMembershipPort guildMembershipPort) {
        this.guildMembershipPort = guildMembershipPort;
    }

    /** @return {@code true} si le joueur voit cette partie : la partie publique est ouverte à tous */
    public boolean canAccessPart(PlayerId player, CommissionBoard commissionBoard, CommissionBoardPart boardPart) {
        return boardPart == CommissionBoardPart.PUBLIC || isGuildMember(player, commissionBoard);
    }

    /** @return {@code true} si le joueur est membre de la guilde propriétaire ; toujours faux au spawn */
    public boolean isGuildMember(PlayerId player, CommissionBoard commissionBoard) {
        return commissionBoard.findGuildId()
                .map(guildId -> guildMembershipPort.isMember(guildId, player))
                .orElse(false);
    }

    /** @return {@code true} si le joueur peut améliorer le tableau et changer sa taxe (Adjoint ou chef) ; toujours faux au spawn */
    public boolean canManageBoard(PlayerId player, CommissionBoard commissionBoard) {
        return findManagedGuildId(player, commissionBoard).isPresent();
    }

    /**
     * @return la guilde propriétaire du tableau, que le joueur peut gérer
     * @throws CommissionBoardManagementNotAllowedException si le joueur ne peut pas gérer le tableau, toujours au spawn
     */
    public GuildId getManagedGuildId(PlayerId player, CommissionBoard commissionBoard) {
        return findManagedGuildId(player, commissionBoard)
                .orElseThrow(() -> new CommissionBoardManagementNotAllowedException(player, commissionBoard.getId()));
    }

    /** @throws CommissionBoardManagementNotAllowedException si le joueur ne peut pas gérer le tableau, toujours au spawn */
    public void requireCanManageBoard(PlayerId player, CommissionBoard commissionBoard) {
        getManagedGuildId(player, commissionBoard);
    }

    /** @return les membres de la guilde propriétaire, à prévenir des gains de la guilde ; liste vide au spawn */
    public List<PlayerId> findGuildMembersByBoard(CommissionBoard commissionBoard) {
        return commissionBoard.findGuildId()
                .map(guildMembershipPort::findMembersByGuild)
                .orElse(List.of());
    }

    private Optional<GuildId> findManagedGuildId(PlayerId player, CommissionBoard commissionBoard) {
        return commissionBoard.findGuildId().filter(guildId -> guildMembershipPort.canManageBoard(guildId, player));
    }
}
