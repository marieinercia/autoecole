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

import ga.inptic.autoecole.dto.CandidatForm;
import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.entity.StatutCandidat;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CategoriePermisRepository;
import ga.inptic.autoecole.service.CandidatService;

/** Gère les pages de consultation et d'édition des candidats. */
@Controller
@RequestMapping("/candidats")
public class CandidatController {

    private static final int TAILLE_PAGE = 5;

    private final CandidatService candidatService;
    private final CategoriePermisRepository categoriePermisRepository;

    public CandidatController(CandidatService candidatService,
            CategoriePermisRepository categoriePermisRepository) {
        this.candidatService = candidatService;
        this.categoriePermisRepository = categoriePermisRepository;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "nom") String tri,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<Candidat> resultat = candidatService.lister(motCle, tri, direction, page, TAILLE_PAGE);

        model.addAttribute("candidats", resultat);
        model.addAttribute("statuts", StatutCandidat.values());
        model.addAttribute("motCle", motCle);
        String triValide = "prenom".equalsIgnoreCase(tri) ? "prenom"
                : "numeroDossier".equalsIgnoreCase(tri) ? "numeroDossier" : "nom";
        model.addAttribute("tri", triValide);
        model.addAttribute("direction", "desc".equalsIgnoreCase(direction) ? "desc" : "asc");
        return "candidats/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@ModelAttribute("candidatForm") CandidatForm candidatForm, Model model) {
        ajouterDonneesFormulaire(model, candidatForm);
        return "candidats/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Candidat candidat = candidatService.trouverParId(id);
            CandidatForm formulaire = convertirEnFormulaire(candidat);
            model.addAttribute("candidatForm", formulaire);
            ajouterDonneesFormulaire(model, formulaire);
            return "candidats/formulaire";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/candidats";
        }
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("candidatForm") CandidatForm candidatForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            ajouterDonneesFormulaire(model, candidatForm);
            return "candidats/formulaire";
        }

        boolean creation = candidatForm.getId() == null;
        try {
            candidatService.enregistrer(convertirEnEntite(candidatForm),
                    candidatForm.getEmailConnexion(),
                    candidatForm.getMotDePasse());
            redirectAttributes.addFlashAttribute("succes",
                    creation ? "Le candidat a été créé." : "Le candidat a été modifié.");
            return "redirect:/candidats";
        } catch (RegleGestionException exception) {
            model.addAttribute("erreur", exception.getMessage());
            ajouterDonneesFormulaire(model, candidatForm);
            return "candidats/formulaire";
        }
    }

    @PostMapping("/{id}/statut")
    public String changerStatut(
            @PathVariable Long id,
            @RequestParam StatutCandidat statut,
            RedirectAttributes redirectAttributes) {
        try {
            candidatService.changerStatut(id, statut);
            redirectAttributes.addFlashAttribute("succes", "Le statut du candidat a été modifié.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/candidats";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            candidatService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Le candidat a été supprimé.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/candidats";
    }

    private void ajouterDonneesFormulaire(Model model, CandidatForm candidatForm) {
        model.addAttribute("categories", categoriePermisRepository.findAll(Sort.by("code")));
        model.addAttribute("statuts", StatutCandidat.values());
        model.addAttribute("estModification", candidatForm.getId() != null);
        boolean aUnCompte = candidatForm.getId() != null
                && candidatService.trouverParId(candidatForm.getId()).getUtilisateur() != null;
        model.addAttribute("aUnCompte", aUnCompte);
    }

    private CandidatForm convertirEnFormulaire(Candidat candidat) {
        CandidatForm formulaire = new CandidatForm();
        formulaire.setId(candidat.getId());
        formulaire.setNumeroDossier(candidat.getNumeroDossier());
        formulaire.setNom(candidat.getNom());
        formulaire.setPrenom(candidat.getPrenom());
        formulaire.setDateNaissance(candidat.getDateNaissance());
        formulaire.setTelephone(candidat.getTelephone());
        formulaire.setDateInscription(candidat.getDateInscription());
        formulaire.setStatut(candidat.getStatut());
        formulaire.setCategoriePermisId(candidat.getCategoriePermis().getId());
        return formulaire;
    }

    private Candidat convertirEnEntite(CandidatForm formulaire) {
        Candidat candidat = new Candidat();
        candidat.setId(formulaire.getId());
        candidat.setNumeroDossier(formulaire.getNumeroDossier());
        candidat.setNom(formulaire.getNom());
        candidat.setPrenom(formulaire.getPrenom());
        candidat.setDateNaissance(formulaire.getDateNaissance());
        candidat.setTelephone(formulaire.getTelephone());
        candidat.setDateInscription(formulaire.getDateInscription());
        candidat.setStatut(formulaire.getStatut());
        if (formulaire.getCategoriePermisId() != null) {
            CategoriePermis categorie = new CategoriePermis();
            categorie.setId(formulaire.getCategoriePermisId());
            candidat.setCategoriePermis(categorie);
        }
        return candidat;
    }
}
