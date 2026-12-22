package onl.tesseract.srp.mail.adapter.mapper;

import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import org.bukkit.Location;

/** Convertit la position d'un meuble en {@link MailboxLocation}. */
public final class MailboxLocationMapper {
    private MailboxLocationMapper() {
    }

    /** @return le bloc qui contient la position */
    public static MailboxLocation toMailboxLocation(Location location) {
        return new MailboxLocation(new WorldName(location.getWorld().getName()),
                location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
}
