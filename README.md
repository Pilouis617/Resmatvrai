Comptes de démonstration : etudiant ou gestionnaire,
mot de passe Demo123!

## Création d'un compte emprunteur

La page `/inscription` permet à un visiteur de créer un compte (nom, prénom, e-mail, mot de passe).

| Fichier | Rôle |
|---|---|
| `templates/inscription.hbs` | le formulaire |
| `controllers/InscriptionController.java` | affiche le formulaire, vérifie les données, redirige vers la connexion |
| `forms/InscriptionForm.java` | les champs et leurs règles (`@NotBlank`, `@Email`, `@Size`) |
| `services/InscriptionService.java` | crée l'utilisateur (mot de passe haché, jamais gestionnaire) |
| `services/CaptchaService.java` | fabrique l'image du captcha et vérifie la réponse (code gardé en session) |
| `controllers/CaptchaController.java` | sert l'image sur `/captcha` |
| `security/CaptchaLoginFilter.java` | refuse la connexion si le captcha est faux (avant de tester le mot de passe) |
| `static/js/inscription.js` | afficher les mots de passe, alerte si les deux sont différents, bouton « Nouvelle image » |

- L'adresse e-mail est unique et sert d'identifiant de connexion (`SecurityConfig` cherche par identifiant, puis par e-mail).
- Mot de passe : de 8 à 72 caractères.
- Captcha (inscription ET connexion) : 6 caractères déformés à recopier (sans 0, O, 1, I, L). Le code est valable 5 minutes et ne sert qu'une fois : après une erreur, il faut recopier la nouvelle image. Le serveur dessine l'image avec `java.awt` ; sur un serveur Linux minimal, il faut des polices installées (par exemple `fontconfig` et `fonts-dejavu-core`).

## Mode sombre

Le bouton « Mode sombre » est dans l'en-tête (`header.hbs`). Il fonctionne en 3 étapes :
1. `header.hbs` : un petit script applique le thème mémorisé (`data-theme` sur `<html>`) dès le chargement ;
2. `app.js` : au clic, il change `data-theme` (`light` / `dark`) et le mémorise dans `localStorage` ;
3. `style.css` : le bloc `:root[data-theme="dark"]` redéfinit les couleurs (variables CSS).

## Accessibilité

- Lien « Aller au contenu » pour naviguer au clavier ;
- chaque champ a un `<label>` relié par son `id` ;
- messages d'erreur annoncés par les lecteurs d'écran (`role="alert"`) ;
- bouton de thème avec `aria-pressed` ; contrastes vérifiés en clair et en sombre.
