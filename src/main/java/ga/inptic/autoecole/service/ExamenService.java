package ga.inptic.autoecole.service;

import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.Examen;
import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.ResultatExamen;
import ga.inptic.autoecole.entity.StatutCandidat;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.entity.TypeExamen;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.ExamenRepository;
import ga.inptic.autoecole.repository.LeconConduiteRepository;

/** Applique la règle R2 et journalise les opérations sur les examens. */
@Service
@Transactional
public class ExamenService {

    private final ExamenRepository examenRepository;
    private final CandidatRepository candidatRepository;
    private final LeconConduiteRepository leconConduiteRepository;
    private final JournalService journalService;

    public ExamenService(ExamenRepository examenRepository,
            CandidatRepository candidatRepository,
            LeconConduiteRepository leconConduiteRepository,
            JournalService journalService) {
        this.examenRepository = examenRepository;
        this.candidatRepository = candidatRepository;
        this.leconConduiteRepository = leconConduiteRepository;
        this.journalService = journalService;
    }

    @Transactional(readOnly = true)
    public Page<Examen> lister(String motCle, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille,
                Sort.by(Sort.Direction.DESC, "dateExamen").and(Sort.by("id")));
        return examenRepository.rechercher(terme, pagination);
    }

    @Transactional(readOnly = true)
    public Examen trouverParId(Long id) {
        return examenRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Examen introuvable."));
    }

    public Examen inscrire(Examen examen) {
        if (examen == null || examen.getType() == null) {
            throw new RegleGestionException("Le type d'examen est obligatoire.");
        }
        if (examen.getDateExamen() == null) {
            throw new RegleGestionException("La date de l'examen est obligatoire.");
        }
        if (examen.getCandidat() == null || examen.getCandidat().getId() == null) {
            throw new RegleGestionException("Le candidat est obligatoire.");
        }

        Long candidatId = examen.getCandidat().getId();
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new RegleGestionException("Le candidat sélectionné est introuvable."));

        if (examenRepository.existsByCandidat_IdAndTypeAndResultat(
                candidatId, examen.getType(), ResultatExamen.EN_ATTENTE)) {
            throw new RegleGestionException("Ce candidat est déjà inscrit à un examen "
                    + examen.getType().name() + " en attente.");
        }

        if (examen.getType() == TypeExamen.CONDUITE) {
            verifierConditionsExamenConduite(candidat);
        }

        examen.setCandidat(candidat);
        examen.setResultat(ResultatExamen.EN_ATTENTE);
        Examen examenEnregistre = examenRepository.save(examen);
        journalService.enregistrer("Inscription examen id=" + examenEnregistre.getId()
                + " type=" + examenEnregistre.getType()
                + " candidat id=" + candidatId);
        return examenEnregistre;
    }

    public Examen saisirResultat(Long id, ResultatExamen resultat) {
        if (resultat == null) {
            throw new RegleGestionException("Le résultat de l'examen est obligatoire.");
        }

        Examen examen = trouverParId(id);
        examen.setResultat(resultat);
        if (examen.getType() == TypeExamen.CONDUITE && resultat == ResultatExamen.ADMIS) {
            Candidat candidat = examen.getCandidat();
            candidat.setStatut(StatutCandidat.ADMIS);
            candidatRepository.save(candidat);
        }

        Examen examenEnregistre = examenRepository.save(examen);
        journalService.enregistrer("Saisie résultat examen id=" + id + " résultat=" + resultat);
        return examenEnregistre;
    }

    public void supprimer(Long id) {
        Examen examen = trouverParId(id);
        examenRepository.delete(examen);
        journalService.enregistrer("Suppression examen id=" + id);
    }

    private void verifierConditionsExamenConduite(Candidat candidat) {
        Long candidatId = candidat.getId();
        if (!examenRepository.existsByCandidat_IdAndTypeAndResultat(
                candidatId, TypeExamen.CODE, ResultatExamen.ADMIS)) {
            throw new RegleGestionException(
                    "Le candidat doit avoir réussi l'examen de code avant de s'inscrire à l'examen de conduite.");
        }

        int heuresMinimales = candidat.getCategoriePermis().getHeuresConduiteMin();
        double heuresEffectuees = leconConduiteRepository
                .findByCandidat_IdAndStatut(candidatId, StatutLecon.EFFECTUEE)
                .stream()
                .mapToDouble(LeconConduite::getDureeMinutes)
                .sum() / 60.0;
        if (heuresEffectuees < heuresMinimales) {
            throw new RegleGestionException(String.format(Locale.FRANCE,
                    "Le candidat doit effectuer au moins %d heures de conduite (heures effectuées : %.1f).",
                    heuresMinimales, heuresEffectuees));
        }
    }
}
