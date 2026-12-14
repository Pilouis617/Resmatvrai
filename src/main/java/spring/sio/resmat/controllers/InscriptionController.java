package spring.sio.resmat.controllers;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import spring.sio.resmat.forms.InscriptionForm;
import spring.sio.resmat.services.CaptchaService;
import spring.sio.resmat.services.InscriptionService;

/**
 * Page publique pour créer un compte emprunteur.
 */
@Controller
@RequestMapping("/inscription")
public class InscriptionController {

    private final InscriptionService inscriptionService;
    private final CaptchaService captchaService;

    public InscriptionController(InscriptionService inscriptionService, CaptchaService captchaService) {
        this.inscriptionService = inscriptionService;
        this.captchaService = captchaService;
    }

    // Affiche le formulaire vide
    @GetMapping
    public String formulaire(ModelMap model) {
        model.put("form", new InscriptionForm());
        return "/inscription";
    }

    // Reçoit le formulaire rempli
    @PostMapping
    public String inscrire(@Valid @ModelAttribute("form") InscriptionForm form, BindingResult result,
                           ModelMap model, RedirectAttributes redirect, HttpSession session) {

        // 1. Les champs respectent-ils les règles de InscriptionForm ?
        if (result.hasErrors()) {
            model.put("erreur", result.getAllErrors().get(0).getDefaultMessage());
            return "/inscription";
        }

        // 2. Le captcha est-il juste ? (vérifié avant de toucher à la base : un robot ne peut pas
        //    tester des e-mails sans l'avoir résolu)
        if (!captchaService.verifier(session, form.getCaptcha())) {
            model.put("erreur", "Les caractères recopiés ne correspondent pas à l'image. Essaie avec la nouvelle image.");
            return "/inscription";
        }

        // 3. Les deux mots de passe sont-ils identiques ?
        if (!form.getMotDePasse().equals(form.getConfirmation())) {
            model.put("erreur", "Les deux mots de passe ne sont pas identiques.");
            return "/inscription";
        }

        // 4. On crée le compte (erreur si l'e-mail existe déjà)
        try {
            inscriptionService.inscrire(form);
        } catch (IllegalArgumentException e) {
            model.put("erreur", e.getMessage());
            return "/inscription";
        }

        redirect.addFlashAttribute("message", "Ton compte a été créé. Connecte-toi pour réserver du matériel.");
        return "redirect:/login";
    }
}
