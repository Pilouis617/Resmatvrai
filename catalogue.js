/*
 * Recherche dynamique dans le catalogue.
 * Sans JavaScript, le formulaire fonctionne quand même (envoi classique en GET).
 */
(function () {
    'use strict';

    var form = document.getElementById('recherche-form');
    var zone = document.getElementById('resultats');
    if (!form || !zone || !window.fetch || !window.URLSearchParams) {
        return;
    }

    var champQ = document.getElementById('q');
    var champCategorie = document.getElementById('categorie');
    var boutonEffacer = document.getElementById('effacer-recherche');
    var lienReinit = document.getElementById('reinitialiser');

    var DELAI = 250; // ms entre la dernière frappe et la requête
    var minuteur = null;
    var controleur = null;
    var derniersParametres = parametres();

    function parametres() {
        var p = new URLSearchParams();
        var q = champQ.value.trim();
        if (q) {
            p.set('q', q);
        }
        if (champCategorie.value) {
            p.set('categorie', champCategorie.value);
        }
        return p.toString();
    }

    function majControles() {
        boutonEffacer.hidden = champQ.value === '';
        lienReinit.hidden = champQ.value.trim() === '' && champCategorie.value === '';
    }

    function terminer() {
        zone.classList.remove('is-loading');
        zone.setAttribute('aria-busy', 'false');
    }

    function afficherErreur() {
        var ancienne = zone.querySelector('[data-erreur-recherche]');
        if (ancienne) {
            ancienne.remove();
        }
        var alerte = document.createElement('div');
        alerte.className = 'alert alert-error';
        alerte.setAttribute('role', 'alert');
        alerte.setAttribute('data-erreur-recherche', '');
        alerte.textContent = 'La recherche a échoué. Vérifie ta connexion et réessaie.';
        zone.insertBefore(alerte, zone.firstChild);
    }

    function charger(forcer) {
        var qs = parametres();
        if (!forcer && qs === derniersParametres) {
            return;
        }

        if (controleur) {
            controleur.abort();
        }
        controleur = typeof AbortController === 'function' ? new AbortController() : null;

        zone.classList.add('is-loading');
        zone.setAttribute('aria-busy', 'true');

        var options = {
            credentials: 'same-origin',
            headers: {'X-Requested-With': 'fetch'}
        };
        if (controleur) {
            options.signal = controleur.signal;
        }

        fetch('/catalogue/resultats' + (qs ? '?' + qs : ''), options)
            .then(function (reponse) {
                // Session expirée : le serveur renvoie vers la page de connexion
                if (reponse.redirected && reponse.url.indexOf('/login') !== -1) {
                    window.location.href = '/login';
                    return null;
                }
                if (!reponse.ok) {
                    throw new Error('HTTP ' + reponse.status);
                }
                return reponse.text();
            })
            .then(function (html) {
                if (html === null) {
                    return;
                }
                zone.innerHTML = html;
                derniersParametres = qs;
                if (window.history && history.replaceState) {
                    history.replaceState(null, '', '/catalogue' + (qs ? '?' + qs : ''));
                }
                terminer();
            })
            .catch(function (erreur) {
                if (erreur && erreur.name === 'AbortError') {
                    return; // une requête plus récente a pris le relais
                }
                afficherErreur();
                terminer();
            });
    }

    champQ.addEventListener('input', function () {
        majControles();
        clearTimeout(minuteur);
        minuteur = setTimeout(function () {
            charger(false);
        }, DELAI);
    });

    champQ.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && champQ.value !== '') {
            e.preventDefault();
            champQ.value = '';
            majControles();
            clearTimeout(minuteur);
            charger(false);
        }
    });

    champCategorie.addEventListener('change', function () {
        majControles();
        clearTimeout(minuteur);
        charger(false);
    });

    form.addEventListener('submit', function (e) {
        e.preventDefault();
        clearTimeout(minuteur);
        charger(true);
    });

    boutonEffacer.addEventListener('click', function () {
        champQ.value = '';
        champQ.focus();
        majControles();
        clearTimeout(minuteur);
        charger(false);
    });

    lienReinit.addEventListener('click', function (e) {
        e.preventDefault();
        champQ.value = '';
        champCategorie.value = '';
        majControles();
        clearTimeout(minuteur);
        charger(false);
        champQ.focus();
    });

    majControles();
})();
