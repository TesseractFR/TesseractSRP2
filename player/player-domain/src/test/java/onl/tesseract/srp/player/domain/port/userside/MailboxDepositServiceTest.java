package onl.tesseract.srp.player.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;
import onl.tesseract.srp.player.domain.port.serverside.MailboxItemRepository;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MailboxDepositServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));

    @Test
    void deposit_addsTheItemToTheMailboxOfThePlayer() {
        // given
        MailboxItemRepository mailboxItemRepository = mock(MailboxItemRepository.class);
        SerializedItem item = new SerializedItem("titane");

        // when
        new MailboxDepositService(mailboxItemRepository).deposit(PLAYER, item);

        // then
        verify(mailboxItemRepository).create(PLAYER, item);
    }
}
