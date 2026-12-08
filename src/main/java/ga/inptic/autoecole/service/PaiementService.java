package ga.inptic.autoecole.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.Paiement;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.PaiementRepository;

/** Applique les règles métier des paiements et du reste à payer. */
@Service
@Transactional
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final CandidatRepository candidatRepository;
    private final JournalService journalService;
    private final BigDecimal pourcentageAcompte;

    public PaiementService(PaiementRepository paiementRepository,
            CandidatRepository candidatRepository,
            JournalService journalService) {
        this(paiementRepository, candidatRepository, journalService, 30);
    }

    @Autowired
    public PaiementService(PaiementRepository paiementRepository,
            CandidatRepository candidatRepository,
            JournalService journalService,
            @Value("${autoecole.acompte-pourcentage:30}") int pourcentageAcompte) {
        this.paiementRepository = paiementRepository;
        this.candidatRepository = candidatRepository;
        this.journalService = journalService;
        this.pourcentageAcompte = new BigDecimal(pourcentageAcompte);
    }

    @Transactional(readOnly = true)
    public Page<Paiement> lister(String motCle, Long candidatId, String tri,
            String direction, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        String champTri = "montant".equalsIgnoreCase(tri) ? "montant"
                : "numeroRecu".equalsIgnoreCase(tri) ? "numeroRecu"
                : "candidat".equalsIgnoreCase(tri) ? "candidat.nom" : "datePaiement";
        Sort.Direction sens = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille, Sort.by(sens, champTri));
        return paiementRepository.listerAvecFiltres(terme, candidatId, pagination);
    }

    @Transactional(readOnly = true)
    public Paiement trouverParId(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Paiement introuvable"));
    }

    public Paiement enregistrer(Paiement paiement) {
        if (paiement.getMontant() == null || paiement.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegleGestionException("Le montant du paiement doit être supérieur à zéro");
        }
        if (paiement.getDatePaiement() == null) {
            throw new RegleGestionException("La date et l'heure du paiement sont obligatoires");
        }
        if (paiement.getMode() == null || paiement.getMode().isBlank()) {
            throw new RegleGestionException("Le mode de paiement est obligatoire");
        }
        if (paiement.getCandidat() == null || paiement.getCandidat().getId() == null) {
            throw new RegleGestionException("Le candidat est obligatoire");
        }

        Candidat candidat = candidatRepository.findById(paiement.getCandidat().getId())
                .orElseThrow(() -> new RegleGestionException("Le candidat sélectionné est introuvable"));
        boolean creation = paiement.getId() == null;
        Paiement existant = creation ? null : trouverParId(paiement.getId());
        String numeroRecu = paiement.getNumeroRecu() == null ? "" : paiement.getNumeroRecu().trim();

        if (numeroRecu.isEmpty()) {
            numeroRecu = creation ? genererNumeroRecu() : existant.getNumeroRecu();
        } else if (creation) {
            if (paiementRepository.existsByNumeroRecuIgnoreCase(numeroRecu)) {
                throw new RegleGestionException("Ce numéro de reçu existe déjà");
            }
        } else if (paiementRepository.existsByNumeroRecuIgnoreCaseAndIdNot(numeroRecu, paiement.getId())) {
            throw new RegleGestionException("Ce numéro de reçu existe déjà");
        }

        BigDecimal dejaPaye = paiementRepository.sommeParCandidatHorsPaiement(
                candidat.getId(), paiement.getId());
        if (dejaPaye == null) {
            dejaPaye = BigDecimal.ZERO;
        }
        BigDecimal resteAPayer = candidat.getCategoriePermis().getFraisFormation().subtract(dejaPaye);
        if (paiement.getMontant().compareTo(resteAPayer) > 0) {
            throw new RegleGestionException("Le montant dépasse le reste à payer ("
                    + resteAPayer.max(BigDecimal.ZERO).toPlainString() + ")");
        }

        Paiement paiementEnregistre;
        if (creation) {
            paiement.setNumeroRecu(numeroRecu);
            paiement.setMode(paiement.getMode().trim());
            paiement.setCandidat(candidat);
            paiementEnregistre = paiementRepository.save(paiement);
        } else {
            existant.setMontant(paiement.getMontant());
            existant.setDatePaiement(paiement.getDatePaiement());
            existant.setMode(paiement.getMode().trim());
            existant.setNumeroRecu(numeroRecu);
            existant.setCandidat(candidat);
            paiementEnregistre = paiementRepository.save(existant);
        }

        recalculerStatutInscription(candidat);
        journalService.enregistrer((creation ? "Création" : "Modification")
                + " paiement id=" + paiementEnregistre.getId()
                + " reçu=" + paiementEnregistre.getNumeroRecu());
        return paiementEnregistre;
    }

    public void supprimer(Long id) {
        Paiement paiement = trouverParId(id);
        Candidat candidat = paiement.getCandidat();
        paiementRepository.delete(paiement);
        recalculerStatutInscription(candidat);
        journalService.enregistrer("Suppression paiement id=" + id
                + " reçu=" + paiement.getNumeroRecu());
    }

    private void recalculerStatutInscription(Candidat candidat) {
        if (candidat.getStatut() == ga.inptic.autoecole.entity.StatutCandidat.ADMIS
                || candidat.getStatut() == ga.inptic.autoecole.entity.StatutCandidat.ABANDON) {
            return;
        }
        BigDecimal total = paiementRepository.sommeParCandidatHorsPaiement(candidat.getId(), null);
        if (total == null) {
            total = BigDecimal.ZERO;
        }
        BigDecimal acompteMinimum = candidat.getCategoriePermis().getFraisFormation()
                .multiply(pourcentageAcompte)
                .divide(new BigDecimal("100"));
        boolean acompteVerifie = total.compareTo(acompteMinimum) >= 0;
        ga.inptic.autoecole.entity.StatutCandidat nouveauStatut =
                acompteVerifie
                        ? ga.inptic.autoecole.entity.StatutCandidat.INSCRIT
                        : ga.inptic.autoecole.entity.StatutCandidat.EN_ATTENTE;
        if (candidat.getStatut() != nouveauStatut) {
            candidat.setStatut(nouveauStatut);
            candidatRepository.save(candidat);
        }
    }

    private String genererNumeroRecu() {
        int annee = LocalDateTime.now().getYear();
        int sequence = 1;
        String numeroRecu;
        do {
            numeroRecu = String.format(Locale.ROOT, "REC-%d-%04d", annee, sequence++);
        } while (paiementRepository.existsByNumeroRecuIgnoreCase(numeroRecu));
        return numeroRecu;
    }
}
