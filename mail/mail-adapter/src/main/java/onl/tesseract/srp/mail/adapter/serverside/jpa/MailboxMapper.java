package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailboxEntity;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import org.springframework.stereotype.Component;

/** Convertit les boîtes aux lettres entre le domaine et la table {@code t_mailboxes}. */
@Component
public class MailboxMapper {

    public MailboxEntity toEntity(Mailbox mailbox) {
        MailboxEntity entity = new MailboxEntity();
        entity.setOwnerUuid(mailbox.owner().value());
        entity.setWorld(mailbox.location().world().value());
        entity.setX(mailbox.location().x());
        entity.setY(mailbox.location().y());
        entity.setZ(mailbox.location().z());
        return entity;
    }

    public Mailbox toDomain(MailboxEntity entity) {
        return new Mailbox(new PlayerId(entity.getOwnerUuid()),
                new MailboxLocation(new WorldName(entity.getWorld()), entity.getX(), entity.getY(), entity.getZ()));
    }
}
