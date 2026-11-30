package spring.sio.resmat.services;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TexteRechercheTest {

    @Test
    void ignoreCasseAccentsEtPonctuation() {
        assertEquals("velo", TexteRecherche.normaliser("Vélo"));
        assertEquals("ecran externe", TexteRecherche.normaliser("ÉCRAN externe"));
        assertEquals("kit d outils", TexteRecherche.normaliser("Kit d’outils"));
        assertEquals("kit d outils", TexteRecherche.normaliser("Kit d'outils"));
    }

    @Test
    void decoupeLaSaisieEnMots() {
        assertEquals(List.of("camera", "video"), TexteRecherche.mots("  CAMÉRA   vidéo "));
        assertTrue(TexteRecherche.mots(null).isEmpty());
        assertTrue(TexteRecherche.mots("   ").isEmpty());
        assertTrue(TexteRecherche.mots("%;--").isEmpty());
    }

    @Test
    void limiteLaLongueurEtLeNombreDeMots() {
        assertEquals(TexteRecherche.LONGUEUR_MAX, TexteRecherche.nettoyer("x".repeat(500)).length());
        assertEquals(10, TexteRecherche.mots("a b c d e f g h i j k l m").size());
    }

    @Test
    void tousLesMotsDoiventEtreTrouves() {
        String texte = TexteRecherche.normaliser("Caméra vidéo — caméra de captation avec trépied");
        assertTrue(TexteRecherche.contientTous(texte, TexteRecherche.mots("trepied camera")));
        assertFalse(TexteRecherche.contientTous(texte, TexteRecherche.mots("camera perceuse")));
    }
}
