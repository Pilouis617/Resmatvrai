package spring.sio.resmat.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.sio.resmat.entities.Categorie;
import spring.sio.resmat.entities.Materiel;
import spring.sio.resmat.entities.TypeMateriel;
import spring.sio.resmat.forms.TypeMaterielForm;
import spring.sio.resmat.repositories.CategorieRepository;
import spring.sio.resmat.repositories.EmpruntRepository;
import spring.sio.resmat.repositories.MaterielRepository;
import spring.sio.resmat.repositories.TypeMaterielRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TypeMaterielService {

    private final TypeMaterielRepository typeMaterielRepository;
    private final CategorieRepository categorieRepository;
    private final MaterielRepository materielRepository;
    private final EmpruntRepository empruntRepository;

    public TypeMaterielService(TypeMaterielRepository typeMaterielRepository,
                               CategorieRepository categorieRepository,
                               MaterielRepository materielRepository,
                               EmpruntRepository empruntRepository) {
        this.typeMaterielRepository = typeMaterielRepository;
        this.categorieRepository = categorieRepository;
        this.materielRepository = materielRepository;
        this.empruntRepository = empruntRepository;
    }

    public List<TypeMateriel> findAll() {
        return typeMaterielRepository.findAllByOrderByNomAsc();
    }

    public List<TypeMateriel> findCatalogue() {
        return typeMaterielRepository.findByAuCatalogueTrueOrderByNomAsc();
    }

    public TypeMateriel findById(UUID id) {
        return typeMaterielRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Type de matériel introuvable."));
    }

    public List<Categorie> findCategories() {
        return categorieRepository.findAllByOrderByLibelleAsc();
    }

    private Categorie trouverOuCreerCategorie(String libelleSaisi) {
        if (libelleSaisi == null || libelleSaisi.isBlank()) {
            throw new IllegalArgumentException("Saisis une catégorie.");
        }

        String libelle = libelleSaisi.trim().replaceAll("\\s+", " ");
        if (libelle.length() > 150) {
            throw new IllegalArgumentException("La catégorie ne doit pas dépasser 150 caractères.");
        }

        return categorieRepository.findByLibelleIgnoreCase(libelle)
                .orElseGet(() -> {
                    Categorie nouvelle = new Categorie();
                    nouvelle.setLibelle(libelle);
                    return categorieRepository.save(nouvelle);
                });
    }

    /**
     * Crée un type (id null) ou modifie un type existant.
     * La catégorie saisie est réutilisée si elle existe, sinon elle est créée.
     */
    @Transactional
    public TypeMateriel enregistrer(UUID id, TypeMaterielForm form) {
        String nom = form.getNom().trim();
        boolean doublon = id == null
                ? typeMaterielRepository.existsByNomIgnoreCase(nom)
                : typeMaterielRepository.existsByNomIgnoreCaseAndIdNot(nom, id);
        if (doublon) {
            throw new IllegalArgumentException("Un type de matériel porte déjà ce nom.");
        }

        Categorie categorie = trouverOuCreerCategorie(form.getCategorieLibelle());

        TypeMateriel type = id == null ? new TypeMateriel() : findById(id);
        type.setNom(nom);
        type.setDescription(form.getDescription() == null ? null : form.getDescription().trim());
        type.setDureeMax(form.getDureeMax());
        type.setAuCatalogue(form.isAuCatalogue());
        type.setCategorie(categorie);
        type = typeMaterielRepository.save(type);
        ajusterExemplaires(type, form.getNbExemplaires() == null ? 0 : form.getNbExemplaires());
        return type;
    }

    /**
     * Amène le nombre d'exemplaires utilisables au nombre demandé :
     * crée les exemplaires manquants, ou retire (suppression logique) des exemplaires
     * qui ne sont pas actuellement sortis.
     */
    private void ajusterExemplaires(TypeMateriel type, int voulu) {
        List<Materiel> actuels = materielRepository
                .findByTypeMaterielIdAndDisponibleTrueAndDeletedFalse(type.getId());
        int difference = voulu - actuels.size();

        if (difference > 0) {
            String base = type.getNom().length() > 60 ? type.getNom().substring(0, 60) : type.getNom();
            int numero = actuels.size();
            for (int i = 0; i < difference; i++) {
                String nomExemplaire;
                do {
                    numero++;
                    nomExemplaire = base + " n°" + numero;
                } while (materielRepository.existsByNomIgnoreCase(nomExemplaire));

                Materiel materiel = new Materiel();
                materiel.setNom(nomExemplaire);
                materiel.setTypeMateriel(type);
                materiel.setDisponible(true);
                materielRepository.save(materiel);
            }
        } else if (difference < 0) {
            Set<UUID> sortis = empruntRepository.findByDateRetourIsNull().stream()
                    .map(e -> e.getMateriel().getId())
                    .collect(Collectors.toSet());
            List<Materiel> libres = actuels.stream().filter(m -> !sortis.contains(m.getId())).toList();
            int aRetirer = -difference;
            if (libres.size() < aRetirer) {
                throw new IllegalArgumentException("Impossible de descendre à " + voulu
                        + " exemplaire(s) : certains sont actuellement empruntés.");
            }
            for (int i = 0; i < aRetirer; i++) {
                libres.get(i).setDeleted(true);
            }
        }
    }

    /**
     * Recherche dans le catalogue par mots-clés (tous les mots doivent être trouvés) et,
     * en option, par catégorie. Sont examinés : le nom, la description, la catégorie
     * et les exemplaires du type. Sans mot-clé, le catalogue complet est renvoyé.
     * Les types dont le nom correspond le mieux sont classés en premier.
     */
    @Transactional(readOnly = true)
    public List<TypeMateriel> rechercherCatalogue(String saisie, UUID categorieId) {
        List<String> mots = TexteRecherche.mots(saisie);
        String phrase = TexteRecherche.normaliser(TexteRecherche.nettoyer(saisie));

        List<TypeMateriel> resultats = new ArrayList<>();
        for (TypeMateriel type : findCatalogue()) {
            if (categorieId != null && !categorieId.equals(type.getCategorie().getId())) {
                continue;
            }
            if (mots.isEmpty() || TexteRecherche.contientTous(texteRecherche(type), mots)) {
                resultats.add(type);
            }
        }

        if (!mots.isEmpty()) {
            Map<UUID, Integer> scores = new HashMap<>();
            for (TypeMateriel type : resultats) {
                scores.put(type.getId(), pertinence(type, mots, phrase));
            }
            resultats.sort(Comparator.comparingInt((TypeMateriel t) -> scores.get(t.getId()))
                    .thenComparing(TypeMateriel::getNom, String.CASE_INSENSITIVE_ORDER));
        }
        return resultats;
    }

    /** Catégories qui ont au moins un type au catalogue, par ordre alphabétique. */
    @Transactional(readOnly = true)
    public List<Categorie> findCategoriesCatalogue() {
        Map<UUID, Categorie> parId = new LinkedHashMap<>();
        for (TypeMateriel type : findCatalogue()) {
            parId.putIfAbsent(type.getCategorie().getId(), type.getCategorie());
        }
        List<Categorie> categories = new ArrayList<>(parId.values());
        categories.sort(Comparator.comparing(Categorie::getLibelle, String.CASE_INSENSITIVE_ORDER));
        return categories;
    }

    private String texteRecherche(TypeMateriel type) {
        StringBuilder texte = new StringBuilder();
        texte.append(type.getNom()).append(' ')
                .append(type.getDescription() == null ? "" : type.getDescription()).append(' ')
                .append(type.getCategorie().getLibelle());
        for (Materiel materiel : type.getMateriels()) {
            if (!materiel.isDeleted()) {
                texte.append(' ').append(materiel.getNom());
            }
        }
        return TexteRecherche.normaliser(texte.toString());
    }

    // 0 = le nom commence par la saisie ... 4 = trouvé ailleurs (description, catégorie, exemplaires)
    private int pertinence(TypeMateriel type, List<String> mots, String phrase) {
        String nom = TexteRecherche.normaliser(type.getNom());
        if (!phrase.isEmpty() && nom.startsWith(phrase)) {
            return 0;
        }
        if (!phrase.isEmpty() && nom.contains(phrase)) {
            return 1;
        }
        if (TexteRecherche.contientTous(nom, mots)) {
            return 2;
        }
        String nomEtCategorie = nom + " " + TexteRecherche.normaliser(type.getCategorie().getLibelle());
        return TexteRecherche.contientTous(nomEtCategorie, mots) ? 3 : 4;
    }

    @Transactional
    public void changerPresenceCatalogue(UUID id, boolean auCatalogue) {
        findById(id).setAuCatalogue(auCatalogue);
    }
}
