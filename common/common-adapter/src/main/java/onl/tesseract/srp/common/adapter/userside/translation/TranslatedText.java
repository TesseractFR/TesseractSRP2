package onl.tesseract.srp.common.adapter.userside.translation;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.lib.translation.LanguageManager;
import onl.tesseract.srp.common.domain.model.PlayerId;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Textes traduits du SRP, lus dans les fichiers de traduction chargés par Core via {@link LanguageManager}.
 * <p>
 * La locale se résout une fois avec {@link #localeOf(PlayerId)} puis se passe aux autres méthodes : la lire
 * auprès de Core interroge le stockage des joueurs, il vaut mieux ne pas le faire à chaque ligne.
 */
public final class TranslatedText {

    private TranslatedText() {
    }

    /**
     * @param player joueur destinataire
     * @return la langue choisie par le joueur, ou la langue par défaut s'il n'en a pas choisi
     */
    public static Locale localeOf(PlayerId player) {
        return LanguageManager.getPlayerLocale(player.value());
    }

    /**
     * Texte traduit, MiniMessage interprété (couleurs comprises).
     *
     * @param key    clé de traduction
     * @param params paramètres à insérer ({@code <nom>} dans le texte)
     * @param locale langue voulue
     * @return le texte traduit, ou la clé si elle n'existe dans aucune langue
     */
    public static Component component(String key, Map<String, ?> params, Locale locale) {
        return LanguageManager.get(key, params, locale);
    }

    /** Variante sans paramètre de {@link #component(String, Map, Locale)}. */
    public static Component component(String key, Locale locale) {
        return LanguageManager.get(key, locale);
    }

    /**
     * Texte traduit sans mise en forme, pour les lores d'items : leurs couleurs restent dans le code et
     * l'{@code ItemLoreBuilder} peut couper les lignes trop longues, ce qu'il ne fait que sur du texte brut.
     *
     * @param key    clé de traduction
     * @param params paramètres à insérer
     * @param locale langue voulue
     * @return le texte traduit, sans balise
     */
    public static String plain(String key, Map<String, ?> params, Locale locale) {
        return PlainTextComponentSerializer.plainText().serialize(component(key, params, locale));
    }

    /** Variante sans paramètre de {@link #plain(String, Map, Locale)}. */
    public static String plain(String key, Locale locale) {
        return plain(key, Map.of(), locale);
    }

    /**
     * Une réplique tirée au hasard parmi les variantes numérotées {@code <baseKey>.1}, {@code <baseKey>.2}…
     * Les variantes sont comptées dans la langue voulue, sinon dans la langue par défaut : un traducteur
     * peut en ajouter ou en retirer sans toucher au code, et une langue n'emprunte pas les répliques d'une autre.
     *
     * @param baseKey clé commune des variantes, sans le numéro
     * @param params  paramètres à insérer
     * @param locale  langue voulue
     * @return la variante tirée, ou {@code <baseKey>.1} en texte si aucune variante n'existe
     */
    public static Component randomVariant(String baseKey, Map<String, ?> params, Locale locale) {
        int count = countVariants(baseKey, locale);
        if (count == 0) {
            count = countVariants(baseKey, LanguageManager.getDefaultLocale());
        }
        int chosen = count == 0 ? 1 : ThreadLocalRandom.current().nextInt(count) + 1;
        return component(baseKey + "." + chosen, params, locale);
    }

    /** Variante sans paramètre de {@link #randomVariant(String, Map, Locale)}. */
    public static Component randomVariant(String baseKey, Locale locale) {
        return randomVariant(baseKey, Map.of(), locale);
    }

    private static int countVariants(String baseKey, Locale locale) {
        Map<String, String> texts = LanguageManager.getLanguages().getOrDefault(locale, Map.of());
        int count = 0;
        while (texts.containsKey(baseKey + "." + (count + 1))) {
            count++;
        }
        return count;
    }
}
