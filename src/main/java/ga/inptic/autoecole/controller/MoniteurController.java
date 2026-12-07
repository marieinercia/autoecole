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

import ga.inptic.autoecole.dto.MoniteurForm;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.service.MoniteurService;

/** Gère les pages de consultation et d'édition des moniteurs. */
@Controller
@RequestMapping("/moniteurs")
public class MoniteurController {

    private static final int TAILLE_PAGE = 5;

    private final MoniteurService moniteurService;

    public MoniteurController(MoniteurService moniteurService) {
        this.moniteurService = moniteurService;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "nom") String tri,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<Moniteur> resultat = moniteurService.lister(motCle, tri, direction, page, TAILLE_PAGE);

        model.addAttribute("moniteurs", resultat);
        model.addAttribute("motCle", motCle);
        model.addAttribute("tri", "prenom".equalsIgnoreCase(tri) ? "prenom" : "nom");
        model.addAttribute("direction", "desc".equalsIgnoreCase(direction) ? "desc" : "asc");
        return "moniteurs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(
            @ModelAttribute("moniteurForm") MoniteurForm moniteurForm,
            Model model) {
        model.addAttribute("estModification", false);
        return "moniteurs/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Moniteur moniteur = moniteurService.trouverParId(id);
            model.addAttribute("moniteurForm", convertirEnFormulaire(moniteur));
            model.addAttribute("moniteurId", id);
            model.addAttribute("estModification", true);
            return "moniteurs/formulaire";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/moniteurs";
        }
    }

    @PostMapping("/enregistrer")
    public String creer(
            @Valid @ModelAttribute("moniteurForm") MoniteurForm moniteurForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("estModification", false);
            return "moniteurs/formulaire";
        }

        try {
            moniteurService.creer(moniteurForm);
            redirectAttributes.addFlashAttribute("succes", "Le moniteur a été créé.");
            return "redirect:/moniteurs";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            redirectAttributes.addFlashAttribute("moniteurForm", moniteurForm);
            return "redirect:/moniteurs/nouveau";
        }
    }

    @PostMapping("/{id}/modifier")
    public String enregistrerModification(
            @PathVariable Long id,
            @Valid @ModelAttribute("moniteurForm") MoniteurForm moniteurForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("moniteurId", id);
            model.addAttribute("estModification", true);
            return "moniteurs/formulaire";
        }

        try {
            moniteurService.modifier(id, moniteurForm);
            redirectAttributes.addFlashAttribute("succes", "Le moniteur a été modifié.");
            return "redirect:/moniteurs";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/moniteurs";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            moniteurService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Le moniteur a été supprimé.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/moniteurs";
    }

    private MoniteurForm convertirEnFormulaire(Moniteur moniteur) {
        return new MoniteurForm(
                moniteur.getNom(),
                moniteur.getPrenom(),
                moniteur.getTelephone(),
                moniteur.isActif(),
                null,
                null);
    }
}
