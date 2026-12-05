package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Set;

/**
 * Ce que les menus de l'hôtel des ventes montrent d'un objet, lu une seule fois : le contrat d'un parchemin vient de la
 * base, et la recherche ne doit pas le relire à chaque lettre tapée.
 *
 * @param title           nom de l'icône
 * @param sortName        nom en texte simple, pour le tri par nom : « Titane », ou « Contrat · Wheat » comme sur le parchemin
 * @param searchableNames noms où chercher le texte saisi ; pour un parchemin, aussi le nom du matériau que son contrat
 *                        demande, pour qu'il apparaisse avec les lots de cet item
 * @param qualities       qualités sous lesquelles l'objet apparaît au filtre : celle du lot, ou la qualité minimale que
 *                        demande le contrat ; aucune si le contrat vient de disparaître
 * @param baseIcon        item de l'icône, copié à chaque icône créée
 * @param description     lignes qui décrivent l'objet, avant celles propres à chaque menu
 */
public record AuctionItemView(Component title, String sortName, List<String> searchableNames, Set<Quality> qualities,
                              ItemStack baseIcon, List<Component> description) {

    public AuctionItemView {
        searchableNames = List.copyOf(searchableNames);
        qualities = Set.copyOf(qualities);
        baseIcon = baseIcon.clone();
        description = List.copyOf(description);
    }
}
