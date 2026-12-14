/* Captcha (pages d'inscription et de connexion) :
   le bouton « Nouvelle image » redemande une image au serveur.
   Le paramètre ?t=... évite que le navigateur réaffiche l'ancienne image. */
(function () {
    'use strict';

    var image = document.getElementById('captcha-image');
    var champ = document.getElementById('captcha');
    var bouton = document.getElementById('captcha-actualiser');
    if (!image || !champ || !bouton) {
        return;
    }

    bouton.hidden = false;
    bouton.addEventListener('click', function () {
        image.src = '/captcha?t=' + Date.now();
        champ.value = '';
        champ.focus();
    });
})();
