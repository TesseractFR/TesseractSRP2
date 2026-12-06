package onl.tesseract.srp.commission.domain.port.userside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.commission.Commission;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDelivery;
import onl.tesseract.srp.commission.domain.model.commission.CommissionId;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardPartAccessDeniedException;
import onl.tesseract.srp.commission.domain.model.exception.CommissionException;
import onl.tesseract.srp.commission.domain.model.exception.CommissionNotAvailableException;
import onl.tesseract.srp.commission.domain.model.exception.ItemQualityTooLowException;
import onl.tesseract.srp.commission.domain.model.exception.NoItemToDeliverException;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionConfigRepository;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionRepository;
import onl.tesseract.srp.commission.domain.port.serverside.GuildIncomePort;
import onl.tesseract.srp.commission.domain.port.serverside.PlayerMaterialPort;
import onl.tesseract.srp.commission.domain.port.serverside.PlayerPaymentPort;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Fait livrer aux joueurs les items d'une commission, et les paie au fil des livraisons. */
public class CommissionDeliveryService {
    private final CommissionRepository commissionRepository;
    private final PlayerMaterialPort playerMaterialPort;
    private final PlayerPaymentPort playerPaymentPort;
    private final GuildIncomePort guildIncomePort;
    private final CommissionConfigRepository commissionConfigRepository;
    private final CommissionBoardService commissionBoardService;
    private final CommissionBoardAccessService commissionBoardAccessService;
    private final CommissionBoardRefillService commissionBoardRefillService;

    public CommissionDeliveryService(CommissionRepository commissionRepository, PlayerMaterialPort playerMaterialPort,
                                     PlayerPaymentPort playerPaymentPort, GuildIncomePort guildIncomePort,
                                     CommissionConfigRepository commissionConfigRepository, CommissionBoardService commissionBoardService,
                                     CommissionBoardAccessService commissionBoardAccessService,
                                     CommissionBoardRefillService commissionBoardRefillService) {
        this.commissionRepository = commissionRepository;
        this.playerMaterialPort = playerMaterialPort;
        this.playerPaymentPort = playerPaymentPort;
        this.guildIncomePort = guildIncomePort;
        this.commissionConfigRepository = commissionConfigRepository;
        this.commissionBoardService = commissionBoardService;
        this.commissionBoardAccessService = commissionBoardAccessService;
        this.commissionBoardRefillService = commissionBoardRefillService;
    }

    /**
     * Calcule ce que le joueur livrerait maintenant : au plus la quantité restante, et le gain qui va avec.
     * Un externe paie la taxe d'usage du tableau au taux en vigueur.
     *
     * @return la livraison, vide si le joueur n'a aucun item à la qualité demandée
     */
    public CommissionDelivery computeDelivery(PlayerId player, CommissionBoard commissionBoard, Commission commission) {
        ItemQuantity ownedQuantity = playerMaterialPort.countAtLeast(player, commission.item().materialName(), commission.item().quality());
        return computeDelivery(commissionBoard, commission, ownedQuantity, commissionBoardAccessService.isGuildMember(player, commissionBoard));
    }

    /**
     * Calcule en une fois ce que le joueur livrerait sur chacune de ces commissions, pour afficher un tableau :
     * l'appartenance à la guilde n'est lue qu'une fois, et l'inventaire n'est compté qu'une fois par matériau et qualité minimale.
     *
     * @return la livraison de chaque commission, avec zéro item pour celles où le joueur n'a rien à livrer
     */
    public Map<CommissionId, CommissionDelivery> computeDeliveries(PlayerId player, CommissionBoard commissionBoard,
                                                                   List<Commission> commissions) {
        boolean isGuildMember = commissionBoardAccessService.isGuildMember(player, commissionBoard);
        Map<RequestedMaterial, ItemQuantity> ownedQuantities = new HashMap<>();
        Map<CommissionId, CommissionDelivery> deliveries = new HashMap<>();
        for (Commission commission : commissions) {
            ItemQuantity ownedQuantity = ownedQuantities.computeIfAbsent(
                    new RequestedMaterial(commission.material(), commission.minimalQuality()),
                    requested -> playerMaterialPort.countAtLeast(player, requested.material(), requested.minimalQuality()));
            deliveries.put(commission.id(), computeDelivery(commissionBoard, commission, ownedQuantity, isGuildMember));
        }
        return Map.copyOf(deliveries);
    }

    private CommissionDelivery computeDelivery(CommissionBoard commissionBoard, Commission commission, ItemQuantity ownedQuantity,
                                               boolean isGuildMember) {
        ItemQuantity itemCount = ownedQuantity.min(commission.getRemainingQuantity());
        MoneyValue itemsValue = commission.computeRewardShareFor(itemCount);
        MoneyValue guildTax = isGuildMember ? MoneyValue.of(0) : commissionBoard.computeUsageTaxOn(itemsValue);
        MoneyValue playerEarnings = new MoneyValue(itemsValue.value().subtract(guildTax.value()));
        boolean completesCommission = !itemCount.isZero() && itemCount.equals(commission.getRemainingQuantity());
        int guildXp = computeGuildXp(commissionBoard, commission, itemCount);
        return new CommissionDelivery(commission.id(), commissionBoard.getId(), itemCount, playerEarnings, guildTax, guildXp,
                isGuildMember, completesCommission);
    }

    /**
     * Livre tout ce que le joueur peut livrer. La progression est enregistrée en premier : si la base
     * échoue, rien n'a été retiré ni versé. Les items sont retirés ensuite, de la plus basse qualité
     * admissible à la plus haute, puis le livreur et la guilde propriétaire sont payés. Une commission
     * terminée laisse aussitôt sa place à une nouvelle.
     *
     * @return la livraison effectuée
     * @throws CommissionNotAvailableException si la commission n'existe plus ou est déjà terminée
     * @throws CommissionBoardPartAccessDeniedException si le joueur n'a pas accès à la partie de la commission
     * @throws ItemQualityTooLowException si le joueur n'a l'item que sous la qualité minimale
     * @throws NoItemToDeliverException si le joueur n'a pas l'item
     */
    public CommissionDelivery deliver(PlayerId player, CommissionId commissionId) {
        Commission commission = commissionRepository.getById(commissionId);
        if (commission.isCompleted()) {
            throw new CommissionNotAvailableException(commissionId);
        }
        CommissionBoard commissionBoard = commissionBoardService.getById(commission.boardId());
        if (!commissionBoardAccessService.canAccessPart(player, commissionBoard, commission.part())) {
            throw new CommissionBoardPartAccessDeniedException(player, commissionId);
        }
        CommissionDelivery delivery = computeDelivery(player, commissionBoard, commission);
        if (delivery.isEmpty()) {
            throw buildNothingToDeliverException(player, commission);
        }

        commissionRepository.recordDelivery(delivery);
        playerMaterialPort.removeAtLeast(player, commission.item().materialName(), commission.item().quality(), delivery.itemCount());
        if (delivery.hasPlayerEarnings()) {
            playerPaymentPort.pay(player, delivery.playerEarnings());
        }
        if (commissionBoard instanceof GuildCommissionBoard guildBoard) {
            guildIncomePort.addCommissionIncome(guildBoard.getGuildId(), delivery.guildTax(), delivery.guildXp());
        }
        if (delivery.completesCommission()) {
            commissionBoardRefillService.refillBoard(commissionBoard);
        }
        return delivery;
    }

    /**
     * L'XP d'une commission vaut sa récompense multipliée par un taux de configuration ; le spawn n'en donne pas.
     *
     * @return XP que la commission donne à la guilde une fois terminée
     */
    public int computeTotalGuildXp(CommissionBoard commissionBoard, Commission commission) {
        return switch (commissionBoard) {
            case SpawnCommissionBoard spawnBoard -> 0;
            case GuildCommissionBoard guildBoard ->
                    (int) Math.round(commission.reward().value().doubleValue() * commissionConfigRepository.getGuildXpPerLys());
        };
    }

    private int computeGuildXp(CommissionBoard commissionBoard, Commission commission, ItemQuantity itemCount) {
        return commission.computeProgressShareOf(computeTotalGuildXp(commissionBoard, commission), itemCount);
    }

    private CommissionException buildNothingToDeliverException(PlayerId player, Commission commission) {
        boolean ownsLowerQuality = !playerMaterialPort.countAtLeast(player, commission.item().materialName(), Quality.POOR).isZero();
        return ownsLowerQuality
                ? new ItemQualityTooLowException(player, commission.id(), commission.item().quality())
                : new NoItemToDeliverException(player, commission.id());
    }

    /** Un matériau à une qualité minimale : deux commissions qui le demandent partagent le même comptage. */
    private record RequestedMaterial(MaterialName material, Quality minimalQuality) {
    }
}
