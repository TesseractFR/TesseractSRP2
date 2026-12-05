package onl.tesseract.srp.job.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

/** Préfixes de chat des messages de métier : neutre, erreur et succès. */
public final class JobChatFormats {
    public static final Component JOB_CHAT_FORMAT = Component.empty().color(NamedTextColor.GRAY)
            .append(Component.empty()
                    .append(Component.text("[", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                    .append(Component.text("Métier", NamedTextColor.GREEN))
                    .append(Component.text("] ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD)));
    public static final Component JOB_CHAT_ERROR = JOB_CHAT_FORMAT.color(NamedTextColor.RED);
    public static final Component JOB_CHAT_SUCCESS = JOB_CHAT_FORMAT.color(NamedTextColor.GREEN);

    private JobChatFormats() {
    }
}
