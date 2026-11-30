package spring.sio.resmat.services;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Outils de normalisation pour la recherche par mots-clés :
 * la recherche ignore la casse, les accents et la ponctuation
 * (« velo » trouve « Vélo », « d'outils » trouve « d’outils »).
 */
public final class TexteRecherche {

    /** Longueur maximale d'une saisie de recherche. */
    public static final int LONGUEUR_MAX = 100;

    private static final int MOTS_MAX = 10;
    private static final Pattern DIACRITIQUES = Pattern.compile("\\p{M}+");
    private static final Pattern SEPARATEURS = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Pattern ESPACES = Pattern.compile("\\s+");

    private TexteRecherche() {
    }

    /** Saisie nettoyée pour l'affichage : sans espaces superflus et limitée à 100 caractères. */
    public static String nettoyer(String saisie) {
        if (saisie == null) {
            return "";
        }
        String texte = ESPACES.matcher(saisie.trim()).replaceAll(" ");
        return texte.length() > LONGUEUR_MAX ? texte.substring(0, LONGUEUR_MAX).trim() : texte;
    }

    /** Minuscules, sans accents, ponctuation remplacée par des espaces simples. */
    public static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String s = texte.replace("œ", "oe").replace("Œ", "OE").replace("æ", "ae").replace("Æ", "AE");
        s = Normalizer.normalize(s, Normalizer.Form.NFD);
        s = DIACRITIQUES.matcher(s).replaceAll("");
        s = s.toLowerCase(Locale.ROOT);
        s = SEPARATEURS.matcher(s).replaceAll(" ");
        return s.trim();
    }

    /** Mots-clés normalisés d'une saisie (10 au maximum). */
    public static List<String> mots(String saisie) {
        List<String> mots = new ArrayList<>();
        String normalise = normaliser(nettoyer(saisie));
        if (normalise.isEmpty()) {
            return mots;
        }
        for (String mot : normalise.split(" ")) {
            if (!mot.isEmpty() && mots.size() < MOTS_MAX) {
                mots.add(mot);
            }
        }
        return mots;
    }

    /** Vrai si le texte (déjà normalisé) contient tous les mots. */
    public static boolean contientTous(String texteNormalise, List<String> mots) {
        for (String mot : mots) {
            if (!texteNormalise.contains(mot)) {
                return false;
            }
        }
        return true;
    }
}
