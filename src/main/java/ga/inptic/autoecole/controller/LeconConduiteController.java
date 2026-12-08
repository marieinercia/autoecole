package ga.inptic.autoecole.controller;

import java.security.Principal;
import java.time.LocalDate;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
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

import ga.inptic.autoecole.dto.LeconConduiteForm;
import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.entity.Vehicule;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.MoniteurRepository;
import ga.inptic.autoecole.repository.VehiculeRepository;
import ga.inptic.autoecole.service.LeconConduiteService;

/** Gère les leçons et le planning personnel des moniteurs. */
@Controller
@RequestMapping("/lecons")
public class LeconConduiteController {

    private static final int TAILLE_PAGE = 10;

    private final LeconConduiteService leconConduiteService;
    private final CandidatRepository candidatRepository;
    private final MoniteurRepository moniteurRepository;
    private final VehiculeRepository vehiculeRepository;

    public LeconConduiteController(LeconConduiteService leconConduiteService,
            CandidatRepository candidatRepository,
            MoniteurRepository moniteurRepository,
            VehiculeRepository vehiculeRepository) {
        this.leconConduiteService = leconConduiteService;
        this.candidatRepository = candidatRepository;
        this.moniteurRepository = moniteurRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    @GetMapping({"", "/"})
    public String lister(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(required = false) StatutLecon statut,
            @RequestParam(required = false) Long candidatId,
            @RequestParam(required = false) Long moniteurId,
            @RequestParam(required = false) Long vehiculeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "dateHeureDebut") String tri,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        Page<LeconConduite> resultat = leconConduiteService.lister(
                motCle, statut, candidatId, moniteurId, vehiculeId,
                dateDebut, dateFin, tri, direction, page, TAILLE_PAGE);

        model.addAttribute("lecons", resultat);
        model.addAttribute("statuts", StatutLecon.values());
        model.addAttribute("candidats", candidatRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
        model.addAttribute("moniteurs", moniteurRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
        model.addAttribute("vehicules", vehiculeRepository.findAll(Sort.by("immatriculation")));
        model.addAttribute("motCle", motCle);
        model.addAttribute("statutSelectionne", statut);
        model.addAttribute("candidatSelectionne", candidatId);
        model.addAttribute("moniteurSelectionne", moniteurId);
        model.addAttribute("vehiculeSelectionne", vehiculeId);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("tri", normaliserTri(tri));
        model.addAttribute("direction", "desc".equalsIgnoreCase(direction) ? "desc" : "asc");
        return "lecons/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@ModelAttribute("leconForm") LeconConduiteForm leconForm, Model model) {
        ajouterDonneesFormulaire(model, leconForm);
        return "lecons/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            LeconConduite lecon = leconConduiteService.trouverParId(id);
            LeconConduiteForm formulaire = convertirEnFormulaire(lecon);
            model.addAttribute("leconForm", formulaire);
            ajouterDonneesFormulaire(model, formulaire);
            return "lecons/formulaire";
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
            return "redirect:/lecons";
        }
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("leconForm") LeconConduiteForm leconForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            ajouterDonneesFormulaire(model, leconForm);
            return "lecons/formulaire";
        }

        boolean creation = leconForm.getId() == null;
        try {
            leconConduiteService.enregistrer(convertirEnEntite(leconForm));
            redirectAttributes.addFlashAttribute("succes",
                    creation ? "La leçon a été créée." : "La leçon a été modifiée.");
            return "redirect:/lecons";
        } catch (RegleGestionException exception) {
            model.addAttribute("erreur", exception.getMessage());
            ajouterDonneesFormulaire(model, leconForm);
            return "lecons/formulaire";
        }
    }

    @PostMapping("/{id}/statut")
    public String changerStatut(
            @PathVariable Long id,
            @RequestParam StatutLecon statut,
            RedirectAttributes redirectAttributes) {
        try {
            leconConduiteService.changerStatut(id, statut);
            redirectAttributes.addFlashAttribute("succes",
                    statut == StatutLecon.ANNULEE
                            ? "La leçon a été annulée."
                            : "Le statut de la leçon a été modifié.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/lecons";
    }

    @PostMapping("/moniteur/{id}/valider")
    public String validerPourMoniteur(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            leconConduiteService.validerPourMoniteur(id, principal.getName());
            redirectAttributes.addFlashAttribute("succes", "La leçon a été validée comme effectuée.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/lecons/moniteur";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            leconConduiteService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "La leçon a été supprimée.");
        } catch (RegleGestionException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/lecons";
    }

    @GetMapping("/moniteur")
    public String planningMoniteur(Principal principal, Model model) {
        model.addAttribute("lecons", leconConduiteService.listerPourMoniteurEmail(principal.getName()));
        return "lecons/moniteur";
    }

    private void ajouterDonneesFormulaire(Model model, LeconConduiteForm leconForm) {
        model.addAttribute("candidats", candidatRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
        model.addAttribute("moniteurs", moniteurRepository.findAll(Sort.by("nom").and(Sort.by("prenom"))));
        model.addAttribute("vehicules", vehiculeRepository.findAll(Sort.by("immatriculation")));
        model.addAttribute("statuts", StatutLecon.values());
        model.addAttribute("estModification", leconForm.getId() != null);
    }

    private String normaliserTri(String tri) {
        if ("statut".equalsIgnoreCase(tri) || "candidat".equalsIgnoreCase(tri)
                || "moniteur".equalsIgnoreCase(tri)) {
            return tri.toLowerCase();
        }
        return "dateHeureDebut";
    }

    private LeconConduiteForm convertirEnFormulaire(LeconConduite lecon) {
        LeconConduiteForm formulaire = new LeconConduiteForm();
        formulaire.setId(lecon.getId());
        formulaire.setDateHeureDebut(lecon.getDateHeureDebut());
        formulaire.setDureeMinutes(lecon.getDureeMinutes());
        formulaire.setStatut(lecon.getStatut());
        formulaire.setCandidatId(lecon.getCandidat().getId());
        formulaire.setMoniteurId(lecon.getMoniteur().getId());
        formulaire.setVehiculeId(lecon.getVehicule().getId());
        return formulaire;
    }

    private LeconConduite convertirEnEntite(LeconConduiteForm formulaire) {
        LeconConduite lecon = new LeconConduite();
        lecon.setId(formulaire.getId());
        lecon.setDateHeureDebut(formulaire.getDateHeureDebut());
        lecon.setDureeMinutes(formulaire.getDureeMinutes());
        lecon.setStatut(formulaire.getStatut());

        if (formulaire.getCandidatId() != null) {
            Candidat candidat = new Candidat();
            candidat.setId(formulaire.getCandidatId());
            lecon.setCandidat(candidat);
        }
        if (formulaire.getMoniteurId() != null) {
            Moniteur moniteur = new Moniteur();
            moniteur.setId(formulaire.getMoniteurId());
            lecon.setMoniteur(moniteur);
        }
        if (formulaire.getVehiculeId() != null) {
            Vehicule vehicule = new Vehicule();
            vehicule.setId(formulaire.getVehiculeId());
            lecon.setVehicule(vehicule);
        }
        return lecon;
    }
}
