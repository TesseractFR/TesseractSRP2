package onl.tesseract.srp.player.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.adapter.serverside.jpa.entity.MailboxItemEntity;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItem;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItemId;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;
import org.springframework.stereotype.Component;

/** Conversion entre un objet de la boîte aux lettres et son entité JPA. */
@Component
public class MailboxItemMapper {

    /** @return l'entité d'un nouvel objet, auquel la base attribuera son identifiant */
    public MailboxItemEntity toEntity(PlayerId owner, SerializedItem item) {
        MailboxItemEntity entity = new MailboxItemEntity();
        entity.setPlayerUuid(owner.value());
        entity.setSerializedItem(item.value());
        return entity;
    }

    public MailboxItemEntity toEntity(MailboxItem mailboxItem) {
        MailboxItemEntity entity = toEntity(mailboxItem.owner(), mailboxItem.item());
        entity.setId(mailboxItem.id().value());
        return entity;
    }

    public MailboxItem toDomain(MailboxItemEntity entity) {
        return new MailboxItem(new MailboxItemId(entity.getId()), new PlayerId(entity.getPlayerUuid()),
                new SerializedItem(entity.getSerializedItem()));
    }
}
