package onl.tesseract.srp.player.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Objet d'une boîte aux lettres, persisté dans la table {@code t_player_mailbox_item}. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "t_player_mailbox_item", indexes = @Index(name = "idx_player_mailbox_item_player", columnList = "player_uuid"))
public class MailboxItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "player_uuid", nullable = false)
    private UUID playerUuid;

    /** Une boîte de shulker pleine dépasse la taille d'une colonne de texte ordinaire. */
    @Column(name = "serialized_item", nullable = false, columnDefinition = "MEDIUMTEXT")
    private String serializedItem;
}
