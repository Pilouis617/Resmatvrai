package spring.sio.resmat.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import spring.sio.resmat.services.CaptchaService;

import java.io.IOException;

/**
 * Fournit l'image du captcha des pages d'inscription et de connexion.
 * Chaque appel tire un nouveau code (l'ancien devient invalide).
 */
@Controller
public class CaptchaController {

    private final CaptchaService captchaService;

    public CaptchaController(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }

    @GetMapping("/captcha")
    @ResponseBody
    public ResponseEntity<byte[]> image(HttpSession session) throws IOException {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.IMAGE_PNG)
                .body(captchaService.genererImage(session));
    }
}
