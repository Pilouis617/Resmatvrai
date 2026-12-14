/* Comportements communs à toutes les pages. */
(function () {
    'use strict';

    // ---------- Mode sombre (3/3) ----------
    // Le thème est écrit dans l'attribut data-theme de <html> ("light" ou "dark").
    // Le fichier style.css change les couleurs selon cet attribut.
    var bouton = document.getElementById('theme-toggle');
    if (bouton) {
        var html = document.documentElement;
        bouton.hidden = false; // le bouton n'apparaît que si le JavaScript fonctionne
        bouton.setAttribute('aria-pressed', html.getAttribute('data-theme') === 'dark');

        bouton.addEventListener('click', function () {
            var theme = html.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
            html.setAttribute('data-theme', theme);
            bouton.setAttribute('aria-pressed', theme === 'dark');
            localStorage.setItem('resmat-theme', theme); // on retient le choix
        });
    }

    // Confirmation avant une action sensible (attribut data-confirm sur le formulaire)
    // et protection contre le double envoi d'un formulaire POST.
    document.addEventListener('submit', function (e) {
        var formulaire = e.target;
        if (!(formulaire instanceof HTMLFormElement)) {
            return;
        }
        var message = formulaire.getAttribute('data-confirm');
        if (message && !window.confirm(message)) {
            e.preventDefault();
            return;
        }
        if (e.defaultPrevented || (formulaire.method || '').toLowerCase() !== 'post') {
            return;
        }
        window.setTimeout(function () {
            var boutons = formulaire.querySelectorAll('button[type="submit"], button:not([type])');
            Array.prototype.forEach.call(boutons, function (bouton) {
                bouton.disabled = true;
                bouton.setAttribute('data-verrouille', '');
            });
        }, 0);
    });

    // Retour arrière du navigateur : on réactive les boutons verrouillés
    window.addEventListener('pageshow', function (e) {
        if (!e.persisted) {
            return;
        }
        var boutons = document.querySelectorAll('button[data-verrouille]');
        Array.prototype.forEach.call(boutons, function (bouton) {
            bouton.disabled = false;
            bouton.removeAttribute('data-verrouille');
        });
    });

    // Les messages de succès disparaissent d'eux-mêmes ; les erreurs restent affichées
    var succes = document.querySelectorAll('.alert-success');
    Array.prototype.forEach.call(succes, function (alerte) {
        window.setTimeout(function () {
            alerte.classList.add('alert-hide');
            window.setTimeout(function () {
                if (alerte.parentNode) {
                    alerte.parentNode.removeChild(alerte);
                }
            }, 400);
        }, 6000);
    });
})();
