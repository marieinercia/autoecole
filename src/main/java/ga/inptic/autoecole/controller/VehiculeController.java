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

import ga.inptic.autoecole.entity.EtatVehicule;
import ga.inptic.autoecole.entity.Vehicule;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.service.VehiculeService;

/** Gère les pages de consultation et d'édition des véhicules. */
@Controller
@RequestMapping("/vehicules")
public class VehiculeController {

    private static final int TAILLE_PAGE = 5;

    private final VehiculeService vehiculeService;

    public VehiculeController(VehiculeService vehiculeService) {
        this.vehiculeService = vehiculeService;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "immatriculation") String tri,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<Vehicule> resultat = vehiculeService.lister(motCle, tri, direction, page, TAILLE_PAGE);

        model.addAttribute("vehicules", resultat);
        model.addAttribute("etats", EtatVehicule.values());
        model.addAttribute("motCle", motCle);
        model.addAttribute("tri", "modele".equalsIgnoreCase(tri) ? "modele" : "immatriculation");
        model.addAttribute("direction", "desc".equalsIgnoreCase(direction) ? "desc" : "asc");
        return "vehicules/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@ModelAttribute("vehicule") Vehicule vehicule, Model model) {
        ajouterDonneesFormulaire(model, vehicule);
        return "vehicules/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @ModelAttribute("vehicule") Vehicule vehicule,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            if (vehicule.getId() == null || !vehicule.getId().equals(id)) {
                vehicule = vehiculeService.trouverParId(id);
                model.addAttribute("vehicule", vehicule);
            }
            ajouterDonneesFormulaire(model, vehicule);
            return "vehicules/formulaire";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/vehicules";
        }
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("vehicule") Vehicule vehicule,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            ajouterDonneesFormulaire(model, vehicule);
            return "vehicules/formulaire";
        }

        boolean creation = vehicule.getId() == null;
        try {
            vehiculeService.enregistrer(vehicule);
            redirectAttributes.addFlashAttribute("succes",
                    creation ? "Le véhicule a été créé." : "Le véhicule a été modifié.");
            return "redirect:/vehicules";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            redirectAttributes.addFlashAttribute("vehicule", vehicule);
            if (creation) {
                return "redirect:/vehicules/nouveau";
            }
            return "redirect:/vehicules/" + vehicule.getId() + "/modifier";
        }
    }

    @PostMapping("/{id}/etat")
    public String changerEtat(
            @PathVariable Long id,
            @RequestParam EtatVehicule etat,
            RedirectAttributes redirectAttributes) {
        try {
            vehiculeService.changerEtat(id, etat);
            redirectAttributes.addFlashAttribute("succes", "L'état du véhicule a été modifié.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/vehicules";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            vehiculeService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Le véhicule a été supprimé.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/vehicules";
    }

    private void ajouterDonneesFormulaire(Model model, Vehicule vehicule) {
        model.addAttribute("etats", EtatVehicule.values());
        model.addAttribute("estModification", vehicule.getId() != null);
    }
}
