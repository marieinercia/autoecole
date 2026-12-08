package ga.inptic.autoecole.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.EtatVehicule;
import ga.inptic.autoecole.entity.Examen;
import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.Paiement;
import ga.inptic.autoecole.entity.ParticipationCode;
import ga.inptic.autoecole.entity.ResultatExamen;
import ga.inptic.autoecole.entity.StatutCandidat;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.entity.Vehicule;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.ExamenRepository;
import ga.inptic.autoecole.repository.LeconConduiteRepository;
import ga.inptic.autoecole.repository.PaiementRepository;
import ga.inptic.autoecole.repository.ParticipationCodeRepository;
import ga.inptic.autoecole.repository.VehiculeRepository;

/** Présente les principaux indicateurs de l'auto-école. */
@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final CandidatRepository candidatRepository;
    private final LeconConduiteRepository leconConduiteRepository;
    private final PaiementRepository paiementRepository;
    private final ParticipationCodeRepository participationCodeRepository;
    private final ExamenRepository examenRepository;
    private final VehiculeRepository vehiculeRepository;

    public DashboardController(CandidatRepository candidatRepository,
            LeconConduiteRepository leconConduiteRepository,
            PaiementRepository paiementRepository,
            ParticipationCodeRepository participationCodeRepository,
            ExamenRepository examenRepository,
            VehiculeRepository vehiculeRepository) {
        this.candidatRepository = candidatRepository;
        this.leconConduiteRepository = leconConduiteRepository;
        this.paiementRepository = paiementRepository;
        this.participationCodeRepository = participationCodeRepository;
        this.examenRepository = examenRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    @GetMapping({"", "/"})
    public String afficher(Authentication authentication, Model model) {
        List<Candidat> candidats = candidatRepository.findAll();
        List<LeconConduite> lecons = leconConduiteRepository.findAll();
        List<Paiement> paiements = paiementRepository.findAll();
        List<ParticipationCode> participationsCode = participationCodeRepository.findAll();
        List<Examen> examens = examenRepository.findAll();
        List<Vehicule> vehicules = vehiculeRepository.findAll();

        model.addAttribute("nomComplet", authentication.getName());
        model.addAttribute("nombreCandidats", candidats.size());
        model.addAttribute("candidatsEnAttente", compterCandidats(candidats, StatutCandidat.EN_ATTENTE));
        model.addAttribute("candidatsInscrits", compterCandidats(candidats, StatutCandidat.INSCRIT));
        model.addAttribute("candidatsAdmis", compterCandidats(candidats, StatutCandidat.ADMIS));
        model.addAttribute("candidatsAbandon", compterCandidats(candidats, StatutCandidat.ABANDON));
        model.addAttribute("leconsPlanifiees", compterLecons(lecons, StatutLecon.PLANIFIEE));
        model.addAttribute("leconsEffectuees", compterLecons(lecons, StatutLecon.EFFECTUEE));
        model.addAttribute("totalPaiements", paiements.stream()
                .map(Paiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        long examensAdmis = examens.stream()
                .filter(examen -> examen.getResultat() == ResultatExamen.ADMIS)
                .count();
        long examensDecides = examens.stream()
                .filter(examen -> examen.getResultat() != ResultatExamen.EN_ATTENTE)
                .count();
        double tauxReussite = examensDecides == 0 ? 0.0 : examensAdmis * 100.0 / examensDecides;
        model.addAttribute("examensAdmis", examensAdmis);
        model.addAttribute("tauxReussite", tauxReussite);
        model.addAttribute("vehiculesDisponibles", compterVehicules(vehicules, EtatVehicule.DISPONIBLE));
        model.addAttribute("vehiculesEnPanne", compterVehicules(vehicules, EtatVehicule.EN_PANNE));

        Map<String, Long> candidatsParCategorie = new HashMap<>();
        candidats.forEach(candidat -> candidatsParCategorie.merge(
                candidat.getCategoriePermis().getCode(), 1L, Long::sum));
        model.addAttribute("candidatsParCategorie",
                candidatsParCategorie.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .map(entry -> Map.of("code", entry.getKey(), "nombre", entry.getValue()))
                        .toList());

        long candidatsImpayes = 0;
        BigDecimal totalImpaye = BigDecimal.ZERO;
        for (Candidat candidat : candidats) {
            BigDecimal paye = paiementRepository.sommeParCandidatHorsPaiement(candidat.getId(), null);
            if (paye == null) {
                paye = BigDecimal.ZERO;
            }
            BigDecimal reste = candidat.getCategoriePermis().getFraisFormation().subtract(paye).max(BigDecimal.ZERO);
            if (reste.compareTo(BigDecimal.ZERO) > 0) {
                candidatsImpayes++;
                totalImpaye = totalImpaye.add(reste);
            }
        }
        model.addAttribute("candidatsImpayes", candidatsImpayes);
        model.addAttribute("totalImpaye", totalImpaye);

        LocalDate limite = LocalDate.now().minusDays(30);
        LocalDate aujourdHui = LocalDate.now();
        List<Candidat> candidatsInactifs = new ArrayList<>();
        for (Candidat candidat : candidats) {
            LocalDate derniereActivite = candidat.getDateInscription();
            for (Paiement paiement : paiements) {
                if (paiement.getCandidat().getId().equals(candidat.getId())) {
                    LocalDate date = paiement.getDatePaiement().toLocalDate();
                    if (!date.isAfter(aujourdHui)
                            && (derniereActivite == null || date.isAfter(derniereActivite))) {
                        derniereActivite = date;
                    }
                }
            }
            for (LeconConduite lecon : lecons) {
                if (lecon.getCandidat().getId().equals(candidat.getId())
                        && lecon.getStatut() == StatutLecon.EFFECTUEE) {
                    LocalDate date = lecon.getDateHeureDebut().toLocalDate();
                    if (!date.isAfter(aujourdHui)
                            && (derniereActivite == null || date.isAfter(derniereActivite))) {
                        derniereActivite = date;
                    }
                }
            }
            for (Examen examen : examens) {
                if (examen.getCandidat().getId().equals(candidat.getId())
                        && examen.getResultat() != ResultatExamen.EN_ATTENTE) {
                    LocalDate date = examen.getDateExamen();
                    if (!date.isAfter(aujourdHui)
                            && (derniereActivite == null || date.isAfter(derniereActivite))) {
                        derniereActivite = date;
                    }
                }
            }
            for (ParticipationCode participation : participationsCode) {
                if (participation.getCandidat().getId().equals(candidat.getId())
                        && participation.isPresent()) {
                    LocalDate date = participation.getSeanceCode().getDateHeure().toLocalDate();
                    if (!date.isAfter(aujourdHui)
                            && (derniereActivite == null || date.isAfter(derniereActivite))) {
                        derniereActivite = date;
                    }
                }
            }
            if (derniereActivite == null || derniereActivite.isBefore(limite)) {
                candidatsInactifs.add(candidat);
            }
        }
        model.addAttribute("candidatsInactifs", candidatsInactifs);
        return "dashboard/index";
    }

    private long compterCandidats(List<Candidat> candidats, StatutCandidat statut) {
        return candidats.stream().filter(candidat -> candidat.getStatut() == statut).count();
    }

    private long compterLecons(List<LeconConduite> lecons, StatutLecon statut) {
        return lecons.stream().filter(lecon -> lecon.getStatut() == statut).count();
    }

    private long compterVehicules(List<Vehicule> vehicules, EtatVehicule etat) {
        return vehicules.stream().filter(vehicule -> vehicule.getEtat() == etat).count();
    }
}
