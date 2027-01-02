package onl.tesseract.srp.player.domain.model;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.exception.NotEnoughIlluminationPointsException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SrpPlayerTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final AccountId ACCOUNT = new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));

    @Test
    void constructor_givesDefaultValuesToNewPlayer() {
        // when
        SrpPlayer player = new SrpPlayer(PLAYER, ACCOUNT);

        // then
        assertEquals(PLAYER, player.getUniqueId());
        assertEquals(ACCOUNT, player.getAccountId());
        assertEquals(PlayerRank.Survivant, player.getRank());
        assertEquals(PlayerRank.Survivant.getTitle().getId(), player.getTitleID());
        assertEquals(0, player.getIlluminationPoints());
    }

    @Test
    void addIlluminationPoints_throwsWithoutChangingPointsWhenPointsAreNotEnough() {
        // given
        SrpPlayer player = new SrpPlayer(PLAYER, PlayerRank.Survivant, ACCOUNT, "Survivant", 5);

        // when / then
        assertThrows(NotEnoughIlluminationPointsException.class, () -> player.addIlluminationPoints(-6));
        assertEquals(5, player.getIlluminationPoints());
    }
}
