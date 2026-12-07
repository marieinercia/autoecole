package ga.inptic.autoecole.service;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.CategoriePermisRepository;

/** Applique les règles métier des catégories de permis. */
@Service
@Transactional
public class CategoriePermisService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final CategoriePermisRepository categoriePermisRepository;
    private final CandidatRepository candidatRepository;
    private final JournalService journalService;

    public CategoriePermisService(CategoriePermisRepository categoriePermisRepository,
            CandidatRepository candidatRepository,
            JournalService journalService) {
        this.categoriePermisRepository = categoriePermisRepository;
        this.candidatRepository = candidatRepository;
        this.journalService = journalService;
    }

    @Transactional(readOnly = true)
    public Page<CategoriePermis> lister(String motCle, String tri, String direction, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        String champTri = "libelle".equalsIgnoreCase(tri) ? "libelle" : "code";
        Sort.Direction sens = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille, Sort.by(sens, champTri));

        return categoriePermisRepository
                .findByCodeContainingIgnoreCaseOrLibelleContainingIgnoreCase(terme, terme, pagination);
    }

    @Transactional(readOnly = true)
    public CategoriePermis trouverParId(Long id) {
        return categoriePermisRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Catégorie de permis introuvable"));
    }

    public CategoriePermis enregistrer(CategoriePermis categoriePermis) {
        if (categoriePermis.getHeuresConduiteMin() <= 0) {
            throw new RegleGestionException("Le nombre minimal d'heures de conduite doit être strictement positif");
        }
        if (categoriePermis.getFraisFormation() == null
                || categoriePermis.getFraisFormation().compareTo(ZERO) < 0) {
            throw new RegleGestionException("Les frais de formation doivent être positifs ou nuls");
        }

        if (categoriePermis.getId() == null) {
            if (categoriePermisRepository.existsByCodeIgnoreCase(categoriePermis.getCode())) {
                throw new RegleGestionException("Ce code de catégorie existe déjà");
            }
        } else {
            trouverParId(categoriePermis.getId());
            if (categoriePermisRepository.existsByCodeIgnoreCaseAndIdNot(
                    categoriePermis.getCode(), categoriePermis.getId())) {
                throw new RegleGestionException("Ce code de catégorie existe déjà");
            }
        }

        boolean creation = categoriePermis.getId() == null;
        CategoriePermis categorieEnregistree = categoriePermisRepository.save(categoriePermis);
        String action = creation ? "Création" : "Modification";
        journalService.enregistrer(action + " catégorie de permis id="
                + categorieEnregistree.getId() + " code=" + categorieEnregistree.getCode());
        return categorieEnregistree;
    }

    public void supprimer(Long id) {
        CategoriePermis categoriePermis = trouverParId(id);
        if (candidatRepository.existsByCategoriePermis_Id(id)) {
            throw new RegleGestionException(
                    "Impossible de supprimer cette catégorie : des candidats l'utilisent");
        }

        categoriePermisRepository.delete(categoriePermis);
        journalService.enregistrer("Suppression catégorie de permis id="
                + id + " code=" + categoriePermis.getCode());
    }
}
