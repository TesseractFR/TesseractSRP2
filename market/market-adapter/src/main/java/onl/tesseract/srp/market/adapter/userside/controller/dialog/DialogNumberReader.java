package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.DialogResponseView;

import java.util.Optional;

/** Lit un nombre entier positif ou nul saisi dans un formulaire. */
public final class DialogNumberReader {

    private DialogNumberReader() {
    }

    /** @return le nombre saisi, ou {@link Optional#empty()} s'il est illisible ou négatif */
    public static Optional<Integer> findNonNegative(DialogResponseView response, String key) {
        try {
            int number = Integer.parseInt(Optional.ofNullable(response.getText(key)).orElse("").trim());
            return number < 0 ? Optional.empty() : Optional.of(number);
        } catch (NumberFormatException _) {
            return Optional.empty();
        }
    }
}
