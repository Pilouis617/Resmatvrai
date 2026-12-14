package spring.sio.resmat.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import spring.sio.resmat.entities.Categorie;
import spring.sio.resmat.entities.TypeMateriel;
import spring.sio.resmat.services.TexteRecherche;
import spring.sio.resmat.services.TypeMaterielService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/catalogue")
public class CatalogueController {

    private final TypeMaterielService typeMaterielService;

    public CatalogueController(TypeMaterielService typeMaterielService) {
        this.typeMaterielService = typeMaterielService;
    }

    /** Page complète : formulaire de recherche et résultats. */
    @GetMapping
    public String index(@RequestParam(required = false) String q,
                        @RequestParam(required = false) String categorie,
                        ModelMap model) {
        preparer(model, q, categorie);
        model.put("navCatalogue", true);
        return "/catalogue/index";
    }

    /** Fragment HTML des résultats, appelé en JavaScript pendant la saisie. */
    @GetMapping("/resultats")
    public String resultats(@RequestParam(required = false) String q,
                            @RequestParam(required = false) String categorie,
                            ModelMap model) {
        preparer(model, q, categorie);
        return "/catalogue/resultats";
    }

    private void preparer(ModelMap model, String saisie, String categorieParam) {
        String q = TexteRecherche.nettoyer(saisie);
        List<Categorie> categories = typeMaterielService.findCategoriesCatalogue();

        // Une catégorie inconnue ou invalide est ignorée plutôt que de provoquer une erreur
        final UUID demandee = lireUuid(categorieParam);
        final UUID selection = demandee != null
                && categories.stream().anyMatch(c -> demandee.equals(c.getId())) ? demandee : null;

        List<TypeMateriel> types = typeMaterielService.rechercherCatalogue(q, selection);
        boolean filtreActif = !q.isEmpty() || selection != null;

        List<Map<String, Object>> optionsCategories = new ArrayList<>();
        for (Categorie c : categories) {
            optionsCategories.add(Map.of(
                    "id", c.getId().toString(),
                    "libelle", c.getLibelle(),
                    "selected", c.getId().equals(selection)));
        }

        model.put("types", types);
        model.put("q", q);
        model.put("aRecherche", !q.isEmpty());
        model.put("filtreActif", filtreActif);
        model.put("categories", optionsCategories);
        model.put("catalogueVide", types.isEmpty() && !filtreActif);
        model.put("aucunResultat", types.isEmpty() && filtreActif);
        model.put("texteResultats", texteResultats(types.size(), filtreActif));
    }

    private String texteResultats(int nb, boolean filtreActif) {
        if (nb == 0) {
            return filtreActif ? "Aucun résultat" : "";
        }
        if (filtreActif) {
            return nb + (nb > 1 ? " résultats" : " résultat");
        }
        return nb + (nb > 1 ? " matériels au catalogue" : " matériel au catalogue");
    }

    private UUID lireUuid(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(valeur.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
