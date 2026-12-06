package onl.tesseract.srp.territory.domain.model.guild;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildTest {
    private Guild guild;

    @BeforeEach
    void setUp() {
        guild = new Guild(UUID.randomUUID(), "Guilde", new Coordinate(0, 0, 0, new ChunkCoord(0, 0, "guildWorld")));
        guild.addMoney(100);
    }

    @Test
    void canPay_returnsTrueWhenBankHoldsExactlyTheAmount() {
        assertTrue(guild.canPay(100));
    }

    @Test
    void canPay_returnsFalseWhenBankHoldsLessThanTheAmount() {
        assertFalse(guild.canPay(101));
    }
}
