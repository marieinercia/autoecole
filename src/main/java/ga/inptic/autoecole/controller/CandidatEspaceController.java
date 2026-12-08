package ga.inptic.autoecole.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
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
import ga.inptic.autoecole.entity.ParticipationCode;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.ExamenRepository;
import ga.inptic.autoecole.repository.LeconConduiteRepository;
import ga.inptic.autoecole.repository.PaiementRepository;
import ga.inptic.autoecole.repository.ParticipationCodeRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;

/** Affiche au candidat sa progression et son dossier de formation. */
@Controller
@RequestMapping("/candidat/espace")
public class CandidatEspaceController {

    private final CandidatRepository candidatRepository;
    private final LeconConduiteRepository leconConduiteRepository;
    private final PaiementRepository paiementRepository;
    private final ExamenRepository examenRepository;
    private final ParticipationCodeRepository participationCodeRepository;
    private final BigDecimal pourcentageAcompte;

    public CandidatEspaceController(CandidatRepository candidatRepository,
            LeconConduiteRepository leconConduiteRepository,
            PaiementRepository paiementRepository,
            ExamenRepository examenRepository,
            ParticipationCodeRepository participationCodeRepository,
            @Value("${autoecole.acompte-pourcentage:30}") int pourcentageAcompte) {
        this.candidatRepository = candidatRepository;
        this.leconConduiteRepository = leconConduiteRepository;
        this.paiementRepository = paiementRepository;
        this.examenRepository = examenRepository;
        this.participationCodeRepository = participationCodeRepository;
        this.pourcentageAcompte = new BigDecimal(pourcentageAcompte);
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
        BigDecimal acompteMinimal = candidat.getCategoriePermis().getFraisFormation()
                .multiply(pourcentageAcompte)
                .divide(new BigDecimal("100"));

        model.addAttribute("candidat", candidat);
        model.addAttribute("nomComplet", candidat.getPrenom() + " " + candidat.getNom());
        model.addAttribute("lecons", lecons);
        model.addAttribute("paiements", paiements);
        model.addAttribute("examens", examens);
        model.addAttribute("heuresEffectuees", heuresEffectuees);
        model.addAttribute("heuresMinimales", candidat.getCategoriePermis().getHeuresConduiteMin());
        model.addAttribute("montantPaye", montantPaye);
        model.addAttribute("resteAPayer", resteAPayer);
        model.addAttribute("acompteMinimal", acompteMinimal);
        return "candidat/espace";
    }

    @GetMapping("/carnet.pdf")
    public void telechargerCarnet(Authentication authentication, HttpServletResponse response) throws Exception {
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
        List<Examen> examens = examenRepository.rechercher(
                        candidat.getNumeroDossier(), Pageable.unpaged())
                .getContent().stream()
                .filter(examen -> examen.getCandidat().getId().equals(candidat.getId()))
                .toList();

        BigDecimal montantPaye = paiements.stream()
                .map(Paiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal reste = candidat.getCategoriePermis().getFraisFormation()
                .subtract(montantPaye).max(BigDecimal.ZERO);
        double heures = lecons.stream()
                .filter(lecon -> lecon.getStatut() == StatutLecon.EFFECTUEE)
                .mapToDouble(lecon -> lecon.getDureeMinutes() / 60.0)
                .sum();

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"carnet-" + candidat.getNumeroDossier() + ".pdf\"");

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();
        document.add(new Paragraph("Carnet de formation - " + candidat.getPrenom() + " "
                + candidat.getNom()));
        document.add(new Paragraph("Numero de dossier : " + candidat.getNumeroDossier()));
        document.add(new Paragraph("Categorie : " + candidat.getCategoriePermis().getCode()
                + " - " + candidat.getCategoriePermis().getLibelle()));
        document.add(new Paragraph("Heures effectuees : " + heures + " h"));
        document.add(new Paragraph("Heures minimales : "
                + candidat.getCategoriePermis().getHeuresConduiteMin() + " h"));
        document.add(new Paragraph("Montant payé : " + montantPaye + " FCFA"));
        document.add(new Paragraph("Solde restant : " + reste + " FCFA"));

        document.add(new Paragraph("Lecons de conduite"));
        for (LeconConduite lecon : lecons) {
            document.add(new Paragraph("- " + lecon.getDateHeureDebut()
                    + " : " + lecon.getDureeMinutes() + " min - " + lecon.getStatut()));
        }
        document.add(new Paragraph("Examens"));
        for (Examen examen : examens) {
            document.add(new Paragraph("- " + examen.getDateExamen() + " : "
                    + examen.getType() + " - " + examen.getResultat()));
        }
        document.add(new Paragraph("Paiements"));
        for (Paiement paiement : paiements) {
            document.add(new Paragraph("- " + paiement.getNumeroRecu() + " : "
                    + paiement.getMontant() + " FCFA"));
        }
        document.add(new Paragraph("Seances de code"));
        for (ParticipationCode participation : participationCodeRepository
                .findByCandidat_IdOrderBySeanceCode_DateHeureAsc(candidat.getId())) {
            document.add(new Paragraph("- " + participation.getSeanceCode().getDateHeure()
                    + " : " + participation.getSeanceCode().getTheme()
                    + " - present=" + (participation.isPresent() ? "oui" : "non")
                    + " - score=" + (participation.getScore() == null ? "-" : participation.getScore())));
        }
        document.close();
    }
}
