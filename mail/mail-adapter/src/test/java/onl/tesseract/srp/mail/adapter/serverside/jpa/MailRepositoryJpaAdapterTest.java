package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.serverside.jpa.repository.MailJpaRepository;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailRepositoryJpaAdapterTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final Mail OLD_MAIL = mailSentAt("2026-12-20T10:00:00Z");
    private static final Mail RECENT_MAIL = mailSentAt("2026-12-21T10:00:00Z");
    private static final Mail NEW_MAIL = mailSentAt("2026-12-22T10:00:00Z");

    private final MailMapper mailMapper = new MailMapper();
    private MailJpaRepository mailJpaRepository;
    private MailRepositoryJpaAdapter mailRepositoryJpaAdapter;

    @BeforeEach
    void setUp() {
        mailJpaRepository = mock(MailJpaRepository.class);
        mailRepositoryJpaAdapter = new MailRepositoryJpaAdapter(mailJpaRepository, mailMapper);
        when(mailJpaRepository.findByRecipientUuid(RECIPIENT.value()))
                .thenReturn(List.of(mailMapper.toEntity(OLD_MAIL), mailMapper.toEntity(RECENT_MAIL)));
    }

    private static Mail mailSentAt(String sentAt) {
        return Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Bonjour"), new MailBody("Ça va ?"),
                Instant.parse(sentAt));
    }

    private List<MailId> findMailIds() {
        return mailRepositoryJpaAdapter.findMailsByRecipient(RECIPIENT).stream().map(Mail::getId).toList();
    }

    @Test
    void findMailsByRecipient_returnsTheMostRecentFirst() {
        // when / then
        assertEquals(List.of(RECENT_MAIL.getId(), OLD_MAIL.getId()), findMailIds());
    }

    @Test
    void findMailsByRecipient_followsSavesAndDeletionsWithoutReadingTheDatabaseAgain() {
        // given
        findMailIds();

        // when
        mailRepositoryJpaAdapter.save(NEW_MAIL);
        mailRepositoryJpaAdapter.deleteById(OLD_MAIL.getId());

        // then
        assertEquals(List.of(NEW_MAIL.getId(), RECENT_MAIL.getId()), findMailIds());
        verify(mailJpaRepository, times(1)).findByRecipientUuid(RECIPIENT.value());
    }

    @Test
    void findMailIdsSentBefore_returnsTheIdsFoundInTheDatabase() {
        // given
        Instant instant = Instant.parse("2026-12-21T00:00:00Z");
        when(mailJpaRepository.findIdsSentBefore(instant)).thenReturn(List.of(OLD_MAIL.getId().value()));

        // when / then
        assertEquals(List.of(OLD_MAIL.getId()), mailRepositoryJpaAdapter.findMailIdsSentBefore(instant));
    }

    @Test
    void getById_throwsOnceACachedMailIsDeleted() {
        // given
        findMailIds();
        MailId deletedId = OLD_MAIL.getId();

        // when
        mailRepositoryJpaAdapter.deleteById(deletedId);

        // then
        assertThrows(MailNotFoundException.class, () -> mailRepositoryJpaAdapter.getById(deletedId));
    }

    @Test
    void getById_throwsWhenTheMailDoesNotExist() {
        // given
        MailId unknownId = MailId.generate();

        // when / then
        assertThrows(MailNotFoundException.class, () -> mailRepositoryJpaAdapter.getById(unknownId));
    }
}
