package ga.inptic.autoecole.controller;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.service.CategoriePermisService;

/** Gère les pages de consultation et d'édition des catégories de permis. */
@Controller
@RequestMapping("/categories")
public class CategoriePermisController {

    private static final int TAILLE_PAGE = 5;

    private final CategoriePermisService categoriePermisService;

    public CategoriePermisController(CategoriePermisService categoriePermisService) {
        this.categoriePermisService = categoriePermisService;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "code") String tri,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<CategoriePermis> resultat = categoriePermisService.lister(
                motCle, tri, direction, page, TAILLE_PAGE);

        model.addAttribute("categories", resultat);
        model.addAttribute("motCle", motCle);
        model.addAttribute("tri", "libelle".equalsIgnoreCase(tri) ? "libelle" : "code");
        model.addAttribute("direction", "desc".equalsIgnoreCase(direction) ? "desc" : "asc");
        return "categories/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(
            @ModelAttribute("categoriePermis") CategoriePermis categoriePermis,
            Model model) {
        model.addAttribute("estModification", categoriePermis.getId() != null);
        return "categories/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @ModelAttribute("categoriePermis") CategoriePermis categoriePermis,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            if (categoriePermis.getId() == null || !categoriePermis.getId().equals(id)) {
                categoriePermis = categoriePermisService.trouverParId(id);
                model.addAttribute("categoriePermis", categoriePermis);
            }
            model.addAttribute("estModification", true);
            return "categories/formulaire";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/categories";
        }
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("categoriePermis") CategoriePermis categoriePermis,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("estModification", categoriePermis.getId() != null);
            return "categories/formulaire";
        }

        boolean creation = categoriePermis.getId() == null;
        try {
            categoriePermisService.enregistrer(categoriePermis);
            redirectAttributes.addFlashAttribute("succes",
                    creation ? "La catégorie a été créée." : "La catégorie a été modifiée.");
            return "redirect:/categories";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            redirectAttributes.addFlashAttribute("categoriePermis", categoriePermis);
            if (creation) {
                return "redirect:/categories/nouveau";
            }
            return "redirect:/categories/" + categoriePermis.getId() + "/modifier";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoriePermisService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "La catégorie a été supprimée.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/categories";
    }
}
