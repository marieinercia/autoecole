package ga.inptic.autoecole.controller;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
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

import ga.inptic.autoecole.dto.SeanceCodeForm;
import ga.inptic.autoecole.entity.SeanceCode;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.service.SeanceCodeService;

/** Gère les séances de code et le suivi de leurs participants. */
@Controller
@RequestMapping("/seances-code")
public class SeanceCodeController {

    private static final int TAILLE_PAGE = 10;

    private final SeanceCodeService seanceCodeService;
    private final CandidatRepository candidatRepository;

    public SeanceCodeController(SeanceCodeService seanceCodeService,
            CandidatRepository candidatRepository) {
        this.seanceCodeService = seanceCodeService;
        this.candidatRepository = candidatRepository;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "dateHeure") String tri,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<SeanceCode> resultat = seanceCodeService.lister(
                motCle, tri, direction, page, TAILLE_PAGE);
        model.addAttribute("seances", resultat);
        model.addAttribute("motCle", motCle);
        model.addAttribute("tri", "theme".equalsIgnoreCase(tri) ? "theme" : "dateHeure");
        model.addAttribute("direction", "desc".equalsIgnoreCase(direction) ? "desc" : "asc");
        return "seances-code/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@ModelAttribute("seanceForm") SeanceCodeForm seanceForm, Model model) {
        model.addAttribute("estModification", false);
        return "seances-code/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            SeanceCode seanceCode = seanceCodeService.trouverParId(id);
            SeanceCodeForm formulaire = convertirEnFormulaire(seanceCode);
            model.addAttribute("seanceForm", formulaire);
            model.addAttribute("estModification", true);
            return "seances-code/formulaire";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/seances-code";
        }
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("seanceForm") SeanceCodeForm seanceForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("estModification", seanceForm.getId() != null);
            return "seances-code/formulaire";
        }

        boolean creation = seanceForm.getId() == null;
        try {
            seanceCodeService.enregistrer(convertirEnEntite(seanceForm));
            redirectAttributes.addFlashAttribute("succes",
                    creation ? "La séance de code a été créée." : "La séance de code a été modifiée.");
            return "redirect:/seances-code";
        } catch (RegleGestionException exception) {
            model.addAttribute("erreur", exception.getMessage());
            model.addAttribute("estModification", !creation);
            return "seances-code/formulaire";
        }
    }

    @GetMapping("/{id}/participations")
    public String participations(
            @PathVariable Long id,
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("seance", seanceCodeService.trouverParId(id));
            model.addAttribute("participations",
                    seanceCodeService.listerParticipations(id, motCle, page, TAILLE_PAGE));
            model.addAttribute("candidats", candidatRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
            model.addAttribute("motCle", motCle);
            return "seances-code/participations";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/seances-code";
        }
    }

    @PostMapping("/{id}/participations/enregistrer")
    public String enregistrerParticipation(
            @PathVariable Long id,
            @RequestParam Long candidatId,
            @RequestParam(required = false, defaultValue = "false") boolean present,
            @RequestParam(required = false) Integer score,
            @RequestParam(defaultValue = "") String motCle,
            RedirectAttributes redirectAttributes) {
        try {
            seanceCodeService.enregistrerParticipation(id, candidatId, present, score);
            redirectAttributes.addFlashAttribute("succes",
                    "La présence et le score du candidat ont été enregistrés.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        if (motCle != null && !motCle.isBlank()) {
            redirectAttributes.addAttribute("motCle", motCle);
        }
        return "redirect:/seances-code/" + id + "/participations";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            seanceCodeService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "La séance de code a été supprimée.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/seances-code";
    }

    private SeanceCodeForm convertirEnFormulaire(SeanceCode seanceCode) {
        SeanceCodeForm formulaire = new SeanceCodeForm();
        formulaire.setId(seanceCode.getId());
        formulaire.setDateHeure(seanceCode.getDateHeure());
        formulaire.setTheme(seanceCode.getTheme());
        return formulaire;
    }

    private SeanceCode convertirEnEntite(SeanceCodeForm formulaire) {
        SeanceCode seanceCode = new SeanceCode();
        seanceCode.setId(formulaire.getId());
        seanceCode.setDateHeure(formulaire.getDateHeure());
        seanceCode.setTheme(formulaire.getTheme());
        return seanceCode;
    }
}
