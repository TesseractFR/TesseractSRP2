package onl.tesseract.srp.player.adapter.userside.controller.message;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.springframework.stereotype.Component;

/** Met en forme les montants affichés dans les commandes et les menus du joueur. */
@Component
public class PlayerMoneyFormatter {

    /** La base garde deux décimales : {@code 500.00} s'affiche {@code 500}. */
    public String formatAmount(@NonNull MoneyValue amount) {
        return amount.value().stripTrailingZeros().toPlainString();
    }
}
