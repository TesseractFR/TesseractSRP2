package onl.tesseract.srp.mail.domain.model.mailbox;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.world.WorldName;

/** Bloc où est posée une boîte aux lettres. */
public record MailboxLocation(@NonNull WorldName world, int x, int y, int z) {

    /** @return le chunk qui contient la boîte, pour savoir à quel territoire elle appartient */
    public ChunkCoord chunkCoord() {
        return new ChunkCoord(x >> 4, z >> 4, world.value());
    }
}
