package onl.tesseract.srp.contract.domain.port.userside;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractClient;
import onl.tesseract.srp.contract.domain.model.contract.ContractId;
import onl.tesseract.srp.contract.domain.model.contract.ContractType;
import onl.tesseract.srp.contract.domain.model.exception.ContractNotFoundException;
import onl.tesseract.srp.contract.domain.port.serverside.ContractRepository;
import onl.tesseract.srp.contract.domain.port.serverside.ContractScrollPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContractScrollServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-15T12:00:00Z");
    private static final PlayerId HOLDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final ContractId VALID_ID = new ContractId(1);
    private static final ContractId EXPIRED_ID = new ContractId(2);
    private static final ContractId DELETED_ID = new ContractId(3);
    private static final Contract VALID = contract(VALID_ID, NOW.plusSeconds(3600));
    private static final Contract EXPIRED = contract(EXPIRED_ID, NOW);

    private static Contract contract(ContractId id, Instant expiresAt) {
        return new Contract(id, ContractType.HARVEST, new ContractClient("farmer"), new MaterialName("wheat"), 10,
                Quality.POOR, MoneyValue.of(100), expiresAt);
    }

    private ContractRepository contractRepository;
    private ContractScrollPort contractScrollPort;
    private ContractScrollService contractScrollService;

    @BeforeEach
    void setUp() {
        contractRepository = mock(ContractRepository.class);
        contractScrollPort = mock(ContractScrollPort.class);
        contractScrollService = new ContractScrollService(contractRepository, contractScrollPort, Clock.fixed(NOW, ZoneOffset.UTC));
        when(contractRepository.findById(VALID_ID)).thenReturn(Optional.of(VALID));
        when(contractRepository.findById(EXPIRED_ID)).thenReturn(Optional.of(EXPIRED));
        when(contractRepository.findById(DELETED_ID)).thenReturn(Optional.empty());
    }

    @Test
    void findValidContract_isEmptyForAnExpiredOrDeletedContract() {
        // when / then
        assertEquals(Optional.of(VALID), contractScrollService.findValidContract(VALID_ID));
        assertEquals(Optional.empty(), contractScrollService.findValidContract(EXPIRED_ID));
        assertEquals(Optional.empty(), contractScrollService.findValidContract(DELETED_ID));
    }

    @Test
    void findValidContractsByHolder_skipsTheScrollsOfExpiredOrDeletedContracts() {
        // given
        when(contractScrollPort.findScrollsByPlayer(HOLDER)).thenReturn(List.of(VALID_ID, EXPIRED_ID, DELETED_ID));

        // when
        List<Contract> contracts = contractScrollService.findValidContractsByHolder(HOLDER);

        // then
        assertEquals(List.of(VALID), contracts);
    }

    @Test
    void giveScroll_recreatesTheScrollFromItsContract() {
        // given
        when(contractRepository.getById(VALID_ID)).thenReturn(VALID);

        // when
        contractScrollService.giveScroll(HOLDER, VALID_ID);

        // then
        verify(contractScrollPort).giveScroll(HOLDER, VALID);
    }

    @Test
    void giveScroll_throwsWhenTheContractNoLongerExists() {
        // given
        when(contractRepository.getById(DELETED_ID)).thenThrow(new ContractNotFoundException(DELETED_ID));

        // when / then
        assertThrows(ContractNotFoundException.class, () -> contractScrollService.giveScroll(HOLDER, DELETED_ID));
        verify(contractScrollPort, never()).giveScroll(any(), any());
    }
}
