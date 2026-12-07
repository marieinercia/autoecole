package ga.inptic.autoecole.service;

import java.time.LocalDate;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.entity.StatutCandidat;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.CategoriePermisRepository;

/** Applique les règles métier des dossiers candidats. */
@Service
@Transactional
public class CandidatService {

    private final CandidatRepository candidatRepository;
    private final CategoriePermisRepository categoriePermisRepository;
    private final JournalService journalService;

    public CandidatService(CandidatRepository candidatRepository,
            CategoriePermisRepository categoriePermisRepository,
            JournalService journalService) {
        this.candidatRepository = candidatRepository;
        this.categoriePermisRepository = categoriePermisRepository;
        this.journalService = journalService;
    }

    @Transactional(readOnly = true)
    public Page<Candidat> lister(String motCle, String tri, String direction, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        String champTri = "prenom".equalsIgnoreCase(tri) ? "prenom"
                : "numeroDossier".equalsIgnoreCase(tri) ? "numeroDossier" : "nom";
        Sort.Direction sens = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille, Sort.by(sens, champTri));

        return candidatRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrNumeroDossierContainingIgnoreCase(
                        terme, terme, terme, pagination);
    }

    @Transactional(readOnly = true)
    public Candidat trouverParId(Long id) {
        return candidatRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Candidat introuvable"));
    }

    public Candidat enregistrer(Candidat candidat) {
        if (candidat.getCategoriePermis() == null || candidat.getCategoriePermis().getId() == null) {
            throw new RegleGestionException("La catégorie de permis est obligatoire");
        }
        CategoriePermis categorie = categoriePermisRepository.findById(candidat.getCategoriePermis().getId())
                .orElseThrow(() -> new RegleGestionException("La catégorie de permis sélectionnée est introuvable"));
        if (candidat.getStatut() == null) {
            throw new RegleGestionException("Le statut du candidat est obligatoire");
        }

        boolean creation = candidat.getId() == null;
        Candidat candidatEnregistre;
        String numeroDossier = candidat.getNumeroDossier() == null
                ? "" : candidat.getNumeroDossier().trim();

        if (creation) {
            if (numeroDossier.isEmpty()) {
                numeroDossier = genererNumeroDossier();
            } else if (candidatRepository.existsByNumeroDossierIgnoreCase(numeroDossier)) {
                throw new RegleGestionException("Ce numéro de dossier existe déjà");
            }

            candidat.setNumeroDossier(numeroDossier);
            candidat.setCategoriePermis(categorie);
            if (candidat.getDateInscription() == null) {
                candidat.setDateInscription(LocalDate.now());
            }
            candidatEnregistre = candidatRepository.save(candidat);
        } else {
            Candidat existant = trouverParId(candidat.getId());
            if (numeroDossier.isEmpty()) {
                numeroDossier = existant.getNumeroDossier();
            } else if (candidatRepository.existsByNumeroDossierIgnoreCaseAndIdNot(
                    numeroDossier, candidat.getId())) {
                throw new RegleGestionException("Ce numéro de dossier existe déjà");
            }

            existant.setNumeroDossier(numeroDossier);
            existant.setNom(candidat.getNom());
            existant.setPrenom(candidat.getPrenom());
            existant.setDateNaissance(candidat.getDateNaissance());
            existant.setTelephone(candidat.getTelephone());
            if (candidat.getDateInscription() != null) {
                existant.setDateInscription(candidat.getDateInscription());
            }
            existant.setStatut(candidat.getStatut());
            existant.setCategoriePermis(categorie);
            candidatEnregistre = candidatRepository.save(existant);
        }

        journalService.enregistrer((creation ? "Création" : "Modification")
                + " candidat id=" + candidatEnregistre.getId()
                + " numéro de dossier=" + candidatEnregistre.getNumeroDossier());
        return candidatEnregistre;
    }

    public Candidat changerStatut(Long id, StatutCandidat statut) {
        if (statut == null) {
            throw new RegleGestionException("Le statut du candidat est obligatoire");
        }

        Candidat candidat = trouverParId(id);
        candidat.setStatut(statut);
        Candidat candidatEnregistre = candidatRepository.save(candidat);
        journalService.enregistrer("Changement de statut du candidat id="
                + id + " statut=" + statut.name());
        return candidatEnregistre;
    }

    public void supprimer(Long id) {
        Candidat candidat = trouverParId(id);
        if (candidatRepository.estRattacheAUneLecon(id)) {
            throw new RegleGestionException(
                    "Impossible de supprimer ce candidat : des leçons lui sont rattachées");
        }
        if (candidatRepository.estRattacheAUnPaiement(id)) {
            throw new RegleGestionException(
                    "Impossible de supprimer ce candidat : des paiements lui sont rattachés");
        }
        if (candidatRepository.estRattacheAUnExamen(id)) {
            throw new RegleGestionException(
                    "Impossible de supprimer ce candidat : des examens lui sont rattachés");
        }

        candidatRepository.delete(candidat);
        journalService.enregistrer("Suppression candidat id="
                + id + " numéro de dossier=" + candidat.getNumeroDossier());
    }

    private String genererNumeroDossier() {
        int annee = LocalDate.now().getYear();
        int sequence = 1;
        String numeroDossier;
        do {
            numeroDossier = String.format(Locale.ROOT, "DOS-%d-%04d", annee, sequence++);
        } while (candidatRepository.existsByNumeroDossierIgnoreCase(numeroDossier));
        return numeroDossier;
    }
}
