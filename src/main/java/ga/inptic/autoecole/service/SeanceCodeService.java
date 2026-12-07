package ga.inptic.autoecole.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.ParticipationCode;
import ga.inptic.autoecole.entity.SeanceCode;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.ParticipationCodeRepository;
import ga.inptic.autoecole.repository.SeanceCodeRepository;

/** Applique les règles métier des séances de code et de leurs participations. */
@Service
@Transactional
public class SeanceCodeService {

    private final SeanceCodeRepository seanceCodeRepository;
    private final ParticipationCodeRepository participationCodeRepository;
    private final CandidatRepository candidatRepository;
    private final JournalService journalService;

    public SeanceCodeService(SeanceCodeRepository seanceCodeRepository,
            ParticipationCodeRepository participationCodeRepository,
            CandidatRepository candidatRepository,
            JournalService journalService) {
        this.seanceCodeRepository = seanceCodeRepository;
        this.participationCodeRepository = participationCodeRepository;
        this.candidatRepository = candidatRepository;
        this.journalService = journalService;
    }

    @Transactional(readOnly = true)
    public Page<SeanceCode> lister(String motCle, String tri, String direction, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        String champTri = "theme".equalsIgnoreCase(tri) ? "theme" : "dateHeure";
        Sort.Direction sens = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille, Sort.by(sens, champTri));
        return seanceCodeRepository.findByThemeContainingIgnoreCase(terme, pagination);
    }

    @Transactional(readOnly = true)
    public SeanceCode trouverParId(Long id) {
        return seanceCodeRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Séance de code introuvable"));
    }

    public SeanceCode enregistrer(SeanceCode seanceCode) {
        if (seanceCode.getDateHeure() == null) {
            throw new RegleGestionException("La date et l'heure de la séance sont obligatoires");
        }
        if (seanceCode.getTheme() == null || seanceCode.getTheme().isBlank()) {
            throw new RegleGestionException("Le thème de la séance est obligatoire");
        }

        boolean creation = seanceCode.getId() == null;
        seanceCode.setTheme(seanceCode.getTheme().trim());
        SeanceCode seanceEnregistree;
        if (creation) {
            seanceEnregistree = seanceCodeRepository.save(seanceCode);
        } else {
            SeanceCode existante = trouverParId(seanceCode.getId());
            existante.setDateHeure(seanceCode.getDateHeure());
            existante.setTheme(seanceCode.getTheme().trim());
            seanceEnregistree = seanceCodeRepository.save(existante);
        }

        journalService.enregistrer((creation ? "Création" : "Modification")
                + " séance de code id=" + seanceEnregistree.getId());
        return seanceEnregistree;
    }

    public void supprimer(Long id) {
        SeanceCode seanceCode = trouverParId(id);
        if (participationCodeRepository.existsBySeanceCode_Id(id)) {
            throw new RegleGestionException(
                    "Impossible de supprimer cette séance : des candidats y sont inscrits");
        }

        seanceCodeRepository.delete(seanceCode);
        journalService.enregistrer("Suppression séance de code id=" + id);
    }

    @Transactional(readOnly = true)
    public Page<ParticipationCode> listerParticipations(Long seanceCodeId, String motCle, int page, int taille) {
        trouverParId(seanceCodeId);
        String terme = motCle == null ? "" : motCle.trim();
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille,
                Sort.by(Sort.Direction.ASC, "candidat.nom").and(Sort.by("candidat.prenom")));
        return participationCodeRepository.rechercherPourSeance(seanceCodeId, terme, pagination);
    }

    public ParticipationCode enregistrerParticipation(
            Long seanceCodeId, Long candidatId, boolean present, Integer score) {
        if (seanceCodeId == null || candidatId == null) {
            throw new RegleGestionException("La séance et le candidat sont obligatoires");
        }
        if (score != null && (score < 0 || score > 40)) {
            throw new RegleGestionException("Le score doit être compris entre 0 et 40");
        }

        SeanceCode seanceCode = trouverParId(seanceCodeId);
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new RegleGestionException("Le candidat sélectionné est introuvable"));
        ParticipationCode participation = participationCodeRepository
                .findBySeanceCode_IdAndCandidat_Id(seanceCodeId, candidatId)
                .orElseGet(() -> new ParticipationCode(false, null, seanceCode, candidat));
        boolean creation = participation.getId() == null;
        participation.setPresent(present);
        participation.setScore(score);
        ParticipationCode participationEnregistree = participationCodeRepository.save(participation);

        journalService.enregistrer((creation ? "Inscription" : "Mise à jour")
                + " participation séance id=" + seanceCodeId
                + " candidat id=" + candidatId);
        return participationEnregistree;
    }
}
