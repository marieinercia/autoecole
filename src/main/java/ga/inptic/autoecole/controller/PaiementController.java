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

import ga.inptic.autoecole.dto.PaiementForm;
import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.Paiement;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.service.PaiementService;

/** Gère les pages de consultation et d'édition des paiements. */
@Controller
@RequestMapping("/paiements")
public class PaiementController {

    private static final int TAILLE_PAGE = 10;

    private final PaiementService paiementService;
    private final CandidatRepository candidatRepository;

    public PaiementController(PaiementService paiementService, CandidatRepository candidatRepository) {
        this.paiementService = paiementService;
        this.candidatRepository = candidatRepository;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(required = false) Long candidatId,
            @RequestParam(defaultValue = "datePaiement") String tri,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<Paiement> resultat = paiementService.lister(
                motCle, candidatId, tri, direction, page, TAILLE_PAGE);
        model.addAttribute("paiements", resultat);
        model.addAttribute("candidats", candidatRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
        model.addAttribute("motCle", motCle);
        model.addAttribute("candidatSelectionne", candidatId);
        model.addAttribute("tri", normaliserTri(tri));
        model.addAttribute("direction", "asc".equalsIgnoreCase(direction) ? "asc" : "desc");
        return "paiements/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@ModelAttribute("paiementForm") PaiementForm paiementForm, Model model) {
        ajouterDonneesFormulaire(model, paiementForm);
        return "paiements/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            PaiementForm formulaire = convertirEnFormulaire(paiementService.trouverParId(id));
            model.addAttribute("paiementForm", formulaire);
            ajouterDonneesFormulaire(model, formulaire);
            return "paiements/formulaire";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/paiements";
        }
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("paiementForm") PaiementForm paiementForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            ajouterDonneesFormulaire(model, paiementForm);
            return "paiements/formulaire";
        }

        boolean creation = paiementForm.getId() == null;
        try {
            paiementService.enregistrer(convertirEnEntite(paiementForm));
            redirectAttributes.addFlashAttribute("succes",
                    creation ? "Le paiement a été enregistré." : "Le paiement a été modifié.");
            return "redirect:/paiements";
        } catch (RegleGestionException exception) {
            model.addAttribute("erreur", exception.getMessage());
            ajouterDonneesFormulaire(model, paiementForm);
            return "paiements/formulaire";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            paiementService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Le paiement a été supprimé.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/paiements";
    }

    private void ajouterDonneesFormulaire(Model model, PaiementForm paiementForm) {
        model.addAttribute("candidats", candidatRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
        model.addAttribute("estModification", paiementForm.getId() != null);
    }

    private String normaliserTri(String tri) {
        if ("montant".equalsIgnoreCase(tri) || "numeroRecu".equalsIgnoreCase(tri)
                || "candidat".equalsIgnoreCase(tri)) {
            return tri.equalsIgnoreCase("numeroRecu") ? "numeroRecu" : tri.toLowerCase();
        }
        return "datePaiement";
    }

    private PaiementForm convertirEnFormulaire(Paiement paiement) {
        PaiementForm formulaire = new PaiementForm();
        formulaire.setId(paiement.getId());
        formulaire.setMontant(paiement.getMontant());
        formulaire.setDatePaiement(paiement.getDatePaiement());
        formulaire.setMode(paiement.getMode());
        formulaire.setNumeroRecu(paiement.getNumeroRecu());
        formulaire.setCandidatId(paiement.getCandidat().getId());
        return formulaire;
    }

    private Paiement convertirEnEntite(PaiementForm formulaire) {
        Paiement paiement = new Paiement();
        paiement.setId(formulaire.getId());
        paiement.setMontant(formulaire.getMontant());
        paiement.setDatePaiement(formulaire.getDatePaiement());
        paiement.setMode(formulaire.getMode());
        paiement.setNumeroRecu(formulaire.getNumeroRecu());
        if (formulaire.getCandidatId() != null) {
            Candidat candidat = new Candidat();
            candidat.setId(formulaire.getCandidatId());
            paiement.setCandidat(candidat);
        }
        return paiement;
    }
}
