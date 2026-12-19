package onl.tesseract.srp.contract.domain.model.ticket;

import onl.tesseract.srp.common.domain.model.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContractTicketBalanceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.randomUUID());

    @Test
    void add_returnsBalanceWithAddedTickets() {
        assertEquals(new ContractTicketBalance(PLAYER, 5), new ContractTicketBalance(PLAYER, 3).add(2));
    }

    @Test
    void add_withNegativeAmount_removesTickets() {
        assertEquals(new ContractTicketBalance(PLAYER, 2), new ContractTicketBalance(PLAYER, 3).add(-1));
    }
}
