package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailEntity;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.sender.MailSender;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Convertit les lettres du domaine en entités JPA et inversement. */
@Component
public class MailMapper {

    public MailEntity toEntity(Mail mail) {
        MailEntity entity = new MailEntity();
        entity.setId(mail.getId().value());
        entity.setRecipientUuid(mail.getRecipient().value());
        switch (mail.getSender()) {
            case PlayerMailSender(PlayerId player) -> entity.setSenderPlayerUuid(player.value());
            case SystemMailSender(SystemMailSource source) -> entity.setSystemSource(source);
        }
        entity.setSubject(mail.getSubject().value());
        entity.setBody(mail.getBody().value());
        entity.setSentAt(mail.getSentAt());
        entity.setStatus(mail.getStatus());
        return entity;
    }

    public Mail toDomain(MailEntity entity) {
        return new Mail(new MailId(entity.getId()), new PlayerId(entity.getRecipientUuid()),
                toSender(entity), new MailSubject(entity.getSubject()),
                new MailBody(entity.getBody()), entity.getSentAt(), entity.getStatus());
    }

    private static MailSender toSender(MailEntity entity) {
        return Optional.ofNullable(entity.getSystemSource())
                .<MailSender>map(SystemMailSender::new)
                .orElseGet(() -> new PlayerMailSender(new PlayerId(entity.getSenderPlayerUuid())));
    }
}
