package spring.sio.resmat.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.sio.resmat.entities.Utilisateur;
import spring.sio.resmat.forms.InscriptionForm;
import spring.sio.resmat.repositories.UtilisateurRepository;

import java.util.UUID;

/**
 * Crée le compte d'un nouvel emprunteur.
 */
@Service
public class InscriptionService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public InscriptionService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void inscrire(InscriptionForm form) {
        String email = form.getEmail().trim().toLowerCase();

        // Un e-mail = un seul compte
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Un compte existe déjà avec cette adresse e-mail.");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom(form.getPrenom().trim());
        utilisateur.setNom(form.getNom().trim());
        utilisateur.setEmail(email);

        // Le mot de passe n'est jamais enregistré en clair : on le "hache" avec BCrypt
        utilisateur.setMotDePasse(passwordEncoder.encode(form.getMotDePasse()));

        // Le champ "login" est limité à 20 caractères : on met un identifiant technique
        // (la personne se connectera avec son e-mail)
        utilisateur.setLogin(UUID.randomUUID().toString().substring(0, 18));

        // Un visiteur qui s'inscrit est toujours un emprunteur, jamais un gestionnaire
        utilisateur.setGestionnaire(false);

        utilisateurRepository.save(utilisateur);
    }
}
