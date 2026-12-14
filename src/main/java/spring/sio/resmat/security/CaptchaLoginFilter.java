package spring.sio.resmat.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import spring.sio.resmat.services.CaptchaService;

import java.io.IOException;

/**
 * Vérifie le captcha AVANT que Spring Security regarde l'identifiant et le mot de passe.
 * Ainsi un robot ne peut pas tester des mots de passe sans avoir résolu l'image.
 * Ne concerne que le POST sur /login.
 */
public class CaptchaLoginFilter extends OncePerRequestFilter {

    private final CaptchaService captchaService;

    public CaptchaLoginFilter(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equals(request.getMethod()) && "/login".equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // verifier() supprime le code dans tous les cas : une nouvelle image sera chargée sur /login
        if (captchaService.verifier(request.getSession(), request.getParameter("captcha"))) {
            chain.doFilter(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/login?captcha");
        }
    }
}
