package spring.sio.resmat.services;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaptchaServiceTest {

    private final CaptchaService service = new CaptchaService();

    private String codeEnSession(MockHttpSession session) {
        return (String) session.getAttribute(CaptchaService.ATTRIBUT_CODE);
    }

    @Test
    void l_image_est_un_png() throws IOException {
        byte[] image = service.genererImage(new MockHttpSession());
        // Tous les fichiers PNG commencent par 0x89 puis les lettres « PNG »
        assertEquals((byte) 0x89, image[0]);
        assertEquals('P', image[1]);
        assertEquals('N', image[2]);
        assertEquals('G', image[3]);
    }

    @Test
    void le_code_a_la_bonne_longueur_et_n_utilise_que_l_alphabet() throws IOException {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        String code = codeEnSession(session);
        assertEquals(CaptchaService.LONGUEUR, code.length());
        for (char c : code.toCharArray()) {
            assertTrue(CaptchaService.ALPHABET.indexOf(c) >= 0);
        }
    }

    @Test
    void le_bon_code_est_accepte_meme_en_minuscules() throws IOException {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        assertTrue(service.verifier(session, codeEnSession(session).toLowerCase()));
    }

    @Test
    void un_mauvais_code_est_refuse() throws IOException {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        assertFalse(service.verifier(session, "XXXXX"));
    }

    @Test
    void le_code_ne_sert_qu_une_fois() throws IOException {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        String code = codeEnSession(session);
        assertTrue(service.verifier(session, code));
        assertFalse(service.verifier(session, code));
    }

    @Test
    void une_erreur_supprime_le_code() throws IOException {
        // Un robot ne peut pas essayer plusieurs réponses sur la même image
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        String code = codeEnSession(session);
        assertFalse(service.verifier(session, "XXXXX"));
        assertNull(codeEnSession(session));
        assertFalse(service.verifier(session, code));
    }

    @Test
    void sans_image_demandee_la_verification_echoue() {
        assertFalse(service.verifier(new MockHttpSession(), "AB3K7"));
    }

    @Test
    void un_code_expire_est_refuse() throws IOException {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        session.setAttribute(CaptchaService.ATTRIBUT_EXPIRATION, System.currentTimeMillis() - 1000);
        assertFalse(service.verifier(session, codeEnSession(session)));
    }

    @Test
    void une_saisie_vide_ou_nulle_est_refusee() throws IOException {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        assertFalse(service.verifier(session, null));
        service.genererImage(session);
        assertFalse(service.verifier(session, ""));
    }

    @Test
    void chaque_image_a_un_nouveau_code() throws IOException {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        String premier = codeEnSession(session);
        service.genererImage(session);
        // 31^5 possibilités : deux codes identiques de suite sont pratiquement impossibles
        assertNotEquals(premier, codeEnSession(session));
    }
}
