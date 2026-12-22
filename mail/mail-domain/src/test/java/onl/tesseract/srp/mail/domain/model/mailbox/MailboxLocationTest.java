package onl.tesseract.srp.mail.domain.model.mailbox;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailboxLocationTest {

    @Test
    void chunkCoord_returnsTheChunkOfTheBlockEvenWithNegativeCoordinates() {
        // given
        MailboxLocation location = new MailboxLocation(new WorldName("elysea"), 17, 64, -1);

        // when / then
        assertEquals(new ChunkCoord(1, -1, "elysea"), location.chunkCoord());
    }
}
