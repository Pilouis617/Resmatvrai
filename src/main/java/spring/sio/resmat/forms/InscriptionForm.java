package spring.sio.resmat.forms;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Les données saisies dans le formulaire d'inscription.
 * Les annotations (@NotBlank, @Size, @Email) vérifient les champs.
 */
public class InscriptionForm {

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 35, message = "Le prénom ne doit pas dépasser 35 caractères.")
    private String prenom;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 35, message = "Le nom ne doit pas dépasser 35 caractères.")
    private String nom;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "L'adresse e-mail n'est pas valide.")
    @Size(max = 255, message = "L'adresse e-mail est trop longue.")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères.")
    private String motDePasse;

    @NotBlank(message = "Confirme ton mot de passe.")
    private String confirmation;

    // Les caractères recopiés depuis l'image du captcha
    @NotBlank(message = "Recopie les caractères de l'image.")
    @Size(max = 10, message = "Le code de l'image est trop long.")
    private String captcha;

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getConfirmation() { return confirmation; }
    public void setConfirmation(String confirmation) { this.confirmation = confirmation; }

    public String getCaptcha() { return captcha; }
    public void setCaptcha(String captcha) { this.captcha = captcha; }
}
