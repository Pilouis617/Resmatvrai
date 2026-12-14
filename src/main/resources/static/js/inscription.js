/* Page d'inscription : deux petites aides pour l'utilisateur.
   Le serveur (InscriptionController) refait de toute façon les vérifications. */
(function () {
    'use strict';

    var motDePasse = document.getElementById('motDePasse');
    var confirmation = document.getElementById('confirmation');
    var message = document.getElementById('message-confirmation');
    var caseAfficher = document.getElementById('afficher-mdp');

    // 1. La case « Afficher les mots de passe » change le type des champs
    //    (type="password" cache les caractères, type="text" les montre).
    caseAfficher.addEventListener('change', function () {
        var type = caseAfficher.checked ? 'text' : 'password';
        motDePasse.type = type;
        confirmation.type = type;
    });

    // 2. On prévient tout de suite si les deux mots de passe sont différents.
    function verifierConfirmation() {
        if (confirmation.value !== '' && confirmation.value !== motDePasse.value) {
            message.textContent = 'Les deux mots de passe ne sont pas identiques.';
        } else {
            message.textContent = '';
        }
    }

    motDePasse.addEventListener('input', verifierConfirmation);
    confirmation.addEventListener('input', verifierConfirmation);
})();
