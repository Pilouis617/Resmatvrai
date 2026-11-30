/*
 * Formulaire de réservation : dates minimales, durée maximale
 * et affichage de la durée choisie. Le serveur revérifie tout.
 */
(function () {
    'use strict';

    var form = document.getElementById('reservation-form');
    if (!form) {
        return;
    }
    var debut = document.getElementById('dateDebut');
    var fin = document.getElementById('dateFin');
    var info = document.getElementById('duree-info');
    var dureeMax = parseInt(form.getAttribute('data-duree-max'), 10);
    var JOUR = 24 * 60 * 60 * 1000;

    function pad(n) {
        return (n < 10 ? '0' : '') + n;
    }

    function versChamp(d) {
        return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
            + 'T' + pad(d.getHours()) + ':' + pad(d.getMinutes());
    }

    function lire(champ) {
        if (!champ.value) {
            return null;
        }
        var d = new Date(champ.value);
        return isNaN(d.getTime()) ? null : d;
    }

    function pluriel(n, mot) {
        return n + ' ' + mot + (n > 1 ? 's' : '');
    }

    function mettreAJour() {
        var d = lire(debut);
        var f = lire(fin);

        var maintenant = new Date();
        maintenant.setSeconds(0, 0);
        debut.min = versChamp(maintenant);

        if (d) {
            fin.min = versChamp(d);
            if (dureeMax > 0) {
                var limite = new Date(d.getTime());
                limite.setDate(limite.getDate() + dureeMax);
                fin.max = versChamp(limite);
            }
        } else {
            fin.removeAttribute('min');
            fin.removeAttribute('max');
        }

        fin.setCustomValidity('');
        var texte = '';
        var erreur = false;

        if (d && f) {
            var ecart = f.getTime() - d.getTime();
            if (ecart <= 0) {
                texte = 'La date de fin doit être après la date de début.';
                fin.setCustomValidity(texte);
                erreur = true;
            } else {
                var jours = Math.floor(ecart / JOUR);
                var heures = Math.floor((ecart % JOUR) / (60 * 60 * 1000));
                var duree = jours > 0
                    ? pluriel(jours, 'jour') + (heures > 0 ? ' et ' + heures + ' h' : '')
                    : (heures > 0 ? heures + ' h' : 'moins d\'une heure');
                if (dureeMax > 0 && ecart > dureeMax * JOUR) {
                    texte = 'Durée choisie : ' + duree + '. Maximum autorisé : ' + pluriel(dureeMax, 'jour') + '.';
                    fin.setCustomValidity('La durée maximale est de ' + pluriel(dureeMax, 'jour') + '.');
                    erreur = true;
                } else {
                    texte = 'Durée choisie : ' + duree
                        + (dureeMax > 0 ? ' (maximum ' + pluriel(dureeMax, 'jour') + ').' : '.');
                }
            }
        }

        if (info) {
            info.textContent = texte;
            info.className = erreur ? 'field-error' : 'field-help';
        }
    }

    debut.addEventListener('input', mettreAJour);
    debut.addEventListener('change', mettreAJour);
    fin.addEventListener('input', mettreAJour);
    fin.addEventListener('change', mettreAJour);
    mettreAJour();
})();
