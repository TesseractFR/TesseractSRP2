package onl.tesseract.srp.player.adapter.serverside.jpa.entity;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SrpPlayerEntityTest {

    @Test
    void toDomain_restoresSavedPlayer() {
        // given
        SrpPlayer player = new SrpPlayer(new PlayerId(UUID.randomUUID()), PlayerRank.Baron, AccountId.generate(), "Noble", 12);

        // when
        SrpPlayer restoredPlayer = SrpPlayerEntity.fromDomain(player).toDomain();

        // then
        assertEquals(player.getUniqueId(), restoredPlayer.getUniqueId());
        assertEquals(player.getRank(), restoredPlayer.getRank());
        assertEquals(player.getAccountId(), restoredPlayer.getAccountId());
        assertEquals(player.getTitleID(), restoredPlayer.getTitleID());
        assertEquals(player.getIlluminationPoints(), restoredPlayer.getIlluminationPoints());
    }
}
