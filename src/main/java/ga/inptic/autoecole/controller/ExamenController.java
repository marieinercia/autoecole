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

import ga.inptic.autoecole.dto.ExamenForm;
import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.Examen;
import ga.inptic.autoecole.entity.ResultatExamen;
import ga.inptic.autoecole.entity.TypeExamen;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.service.ExamenService;

/** Gère la consultation, l'inscription et le suivi des résultats d'examen. */
@Controller
@RequestMapping("/examens")
public class ExamenController {

    private static final int TAILLE_PAGE = 10;

    private final ExamenService examenService;
    private final CandidatRepository candidatRepository;

    public ExamenController(ExamenService examenService, CandidatRepository candidatRepository) {
        this.examenService = examenService;
        this.candidatRepository = candidatRepository;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<Examen> examens = examenService.lister(motCle, page, TAILLE_PAGE);
        model.addAttribute("examens", examens);
        model.addAttribute("motCle", motCle);
        model.addAttribute("resultats", ResultatExamen.values());
        return "examens/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@ModelAttribute("examenForm") ExamenForm examenForm, Model model) {
        ajouterDonneesFormulaire(model);
        return "examens/formulaire";
    }

    @PostMapping("/nouveau")
    public String inscrire(
            @Valid @ModelAttribute("examenForm") ExamenForm examenForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            ajouterDonneesFormulaire(model);
            return "examens/formulaire";
        }

        try {
            examenService.inscrire(convertirEnEntite(examenForm));
            redirectAttributes.addFlashAttribute("succes", "Le candidat a été inscrit à l'examen.");
            return "redirect:/examens";
        } catch (RegleGestionException exception) {
            model.addAttribute("erreur", exception.getMessage());
            ajouterDonneesFormulaire(model);
            return "examens/formulaire";
        }
    }

    @PostMapping("/{id}/resultat")
    public String saisirResultat(
            @PathVariable Long id,
            @RequestParam ResultatExamen resultat,
            RedirectAttributes redirectAttributes) {
        try {
            examenService.saisirResultat(id, resultat);
            redirectAttributes.addFlashAttribute("succes", "Le résultat de l'examen a été enregistré.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/examens";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            examenService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "L'examen a été supprimé.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/examens";
    }

    private void ajouterDonneesFormulaire(Model model) {
        model.addAttribute("candidats",
                candidatRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
        model.addAttribute("types", TypeExamen.values());
    }

    private Examen convertirEnEntite(ExamenForm formulaire) {
        Candidat candidat = new Candidat();
        candidat.setId(formulaire.getCandidatId());
        return new Examen(formulaire.getType(), formulaire.getDateExamen(),
                ResultatExamen.EN_ATTENTE, candidat);
    }
}
