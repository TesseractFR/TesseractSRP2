package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;

import java.text.Normalizer;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Recherche en cours d'un joueur dans l'hôtel des ventes : texte saisi, tri et qualité affichée. Elle survit à la
 * réouverture de la fenêtre, après un achat ou un retour depuis un sous-menu.
 */
final class AuctionSearch {
    /** Position dans le cycle des qualités : 0 pour toutes, puis une qualité à la fois. */
    private int qualityFilterIndex;
    private AuctionSort sort = AuctionSort.MOST_RECENT;
    private String text = "";

    String getText() {
        return text;
    }

    void changeText(String newText) {
        text = newText;
    }

    void clearText() {
        text = "";
    }

    AuctionSort getSort() {
        return sort;
    }

    void selectNextSort() {
        sort = sort.next();
    }

    void selectNextQuality() {
        qualityFilterIndex = (qualityFilterIndex + 1) % (Quality.values().length + 1);
    }

    /** @return la qualité affichée, ou {@link Optional#empty()} si toutes les qualités le sont */
    Optional<Quality> findQuality() {
        if (qualityFilterIndex == 0) {
            return Optional.empty();
        }
        return Optional.of(Quality.values()[qualityFilterIndex - 1]);
    }

    /**
     * @param searchableTexts textes où chercher pour une annonce : noms de l'objet, nom du vendeur
     * @param qualities       qualités sous lesquelles une annonce apparaît au filtre : celle du lot, ou la qualité minimale
     *                        que demande un parchemin
     * @return les annonces qui correspondent au texte et à la qualité, dans l'ordre du tri
     */
    List<AuctionListing> apply(Collection<AuctionListing> listings, Function<AuctionListing, String> itemNames,
                               Function<AuctionListing, List<String>> searchableTexts,
                               Function<AuctionListing, Set<Quality>> qualities) {
        String normalizedText = normalize(text);
        Optional<Quality> shownQuality = findQuality();
        return listings.stream()
                .filter(listing -> shownQuality.map(quality -> qualities.apply(listing).contains(quality)).orElse(true))
                .filter(listing -> normalizedText.isBlank()
                        || searchableTexts.apply(listing).stream().anyMatch(candidate -> normalize(candidate).contains(normalizedText)))
                .sorted(sort.getComparator(itemNames))
                .toList();
    }

    /** Sans accents ni majuscules : « epee » trouve « Épée ». */
    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
