package ga.inptic.autoecole.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.core.Authentication;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.Examen;
import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.Paiement;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.ExamenRepository;
import ga.inptic.autoecole.repository.LeconConduiteRepository;
import ga.inptic.autoecole.repository.PaiementRepository;

/** Affiche au candidat sa progression et son dossier de formation. */
@Controller
@RequestMapping("/candidat/espace")
public class CandidatEspaceController {

    private final CandidatRepository candidatRepository;
    private final LeconConduiteRepository leconConduiteRepository;
    private final PaiementRepository paiementRepository;
    private final ExamenRepository examenRepository;

    public CandidatEspaceController(CandidatRepository candidatRepository,
            LeconConduiteRepository leconConduiteRepository,
            PaiementRepository paiementRepository,
            ExamenRepository examenRepository) {
        this.candidatRepository = candidatRepository;
        this.leconConduiteRepository = leconConduiteRepository;
        this.paiementRepository = paiementRepository;
        this.examenRepository = examenRepository;
    }

    @GetMapping({"", "/"})
    @Transactional(readOnly = true)
    public String afficher(Authentication authentication, Model model) {
        Candidat candidat = candidatRepository.findAll().stream()
                .filter(element -> element.getUtilisateur() != null
                        && authentication.getName().equals(element.getUtilisateur().getEmail()))
                .findFirst()
                .orElseThrow(() -> new RegleGestionException(
                        "Aucun dossier candidat n'est associé à votre compte."));

        List<LeconConduite> lecons = new ArrayList<>();
        for (StatutLecon statut : StatutLecon.values()) {
            lecons.addAll(leconConduiteRepository.findByCandidat_IdAndStatut(candidat.getId(), statut));
        }
        lecons.sort(Comparator.comparing(LeconConduite::getDateHeureDebut));

        List<Paiement> paiements = paiementRepository
                .listerAvecFiltres("", candidat.getId(), Pageable.unpaged())
                .getContent();
        BigDecimal montantPaye = paiements.stream()
                .map(Paiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal resteAPayer = candidat.getCategoriePermis().getFraisFormation()
                .subtract(montantPaye)
                .max(BigDecimal.ZERO);

        List<Examen> examens = examenRepository.rechercher(
                        candidat.getNumeroDossier(), Pageable.unpaged())
                .getContent().stream()
                .filter(examen -> examen.getCandidat().getId().equals(candidat.getId()))
                .sorted(Comparator.comparing(Examen::getDateExamen).reversed())
                .toList();

        double heuresEffectuees = lecons.stream()
                .filter(lecon -> lecon.getStatut() == StatutLecon.EFFECTUEE)
                .mapToDouble(lecon -> lecon.getDureeMinutes() / 60.0)
                .sum();

        model.addAttribute("candidat", candidat);
        model.addAttribute("nomComplet", candidat.getPrenom() + " " + candidat.getNom());
        model.addAttribute("lecons", lecons);
        model.addAttribute("paiements", paiements);
        model.addAttribute("examens", examens);
        model.addAttribute("heuresEffectuees", heuresEffectuees);
        model.addAttribute("heuresMinimales", candidat.getCategoriePermis().getHeuresConduiteMin());
        model.addAttribute("montantPaye", montantPaye);
        model.addAttribute("resteAPayer", resteAPayer);
        return "candidat/espace";
    }
}
