package spring.sio.resmat.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import spring.sio.resmat.services.CaptchaService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class CaptchaLoginFilterTest {

    private final CaptchaService service = new CaptchaService();
    private final CaptchaLoginFilter filtre = new CaptchaLoginFilter(service);

    private MockHttpServletRequest connexion(MockHttpSession session, String captcha) {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST", "/login");
        requete.setServletPath("/login");
        requete.setSession(session);
        requete.setParameter("username", "etudiant");
        requete.setParameter("password", "Demo123!");
        if (captcha != null) {
            requete.setParameter("captcha", captcha);
        }
        return requete;
    }

    @Test
    void un_mauvais_captcha_est_redirige_vers_la_page_de_connexion() throws Exception {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        MockHttpServletResponse reponse = new MockHttpServletResponse();
        MockFilterChain chaine = new MockFilterChain();

        filtre.doFilter(connexion(session, "XXXXXX"), reponse, chaine);

        assertEquals("/login?captcha", reponse.getRedirectedUrl());
        assertNull(chaine.getRequest()); // la requête n'est pas transmise à Spring Security
    }

    @Test
    void sans_captcha_la_connexion_est_refusee() throws Exception {
        MockHttpServletResponse reponse = new MockHttpServletResponse();
        MockFilterChain chaine = new MockFilterChain();
        filtre.doFilter(connexion(new MockHttpSession(), null), reponse, chaine);
        assertEquals("/login?captcha", reponse.getRedirectedUrl());
        assertNull(chaine.getRequest());
    }

    @Test
    void le_bon_captcha_laisse_passer_la_requete() throws Exception {
        MockHttpSession session = new MockHttpSession();
        service.genererImage(session);
        String code = (String) session.getAttribute(CaptchaService.ATTRIBUT_CODE);
        MockHttpServletResponse reponse = new MockHttpServletResponse();
        MockFilterChain chaine = new MockFilterChain();

        filtre.doFilter(connexion(session, code), reponse, chaine);

        assertNotNull(chaine.getRequest());
        assertNull(reponse.getRedirectedUrl());
    }

    @Test
    void les_autres_pages_ne_sont_pas_concernees() throws Exception {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", "/login");
        requete.setServletPath("/login");
        MockFilterChain chaine = new MockFilterChain();
        filtre.doFilter(requete, new MockHttpServletResponse(), chaine);
        assertNotNull(chaine.getRequest());
    }
}
