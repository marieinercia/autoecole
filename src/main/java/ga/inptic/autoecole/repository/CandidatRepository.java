package ga.inptic.autoecole.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ga.inptic.autoecole.entity.Candidat;

public interface CandidatRepository extends JpaRepository<Candidat, Long> {

    Page<Candidat> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrNumeroDossierContainingIgnoreCase(
            String nom, String prenom, String numeroDossier, Pageable pageable);

    boolean existsByNumeroDossierIgnoreCase(String numeroDossier);

    boolean existsByNumeroDossierIgnoreCaseAndIdNot(String numeroDossier, Long id);

    boolean existsByCategoriePermis_Id(Long categoriePermisId);

    @Query("select case when count(l) > 0 then true else false end "
            + "from LeconConduite l where l.candidat.id = :candidatId")
    boolean estRattacheAUneLecon(@Param("candidatId") Long candidatId);

    @Query("select case when count(p) > 0 then true else false end "
            + "from Paiement p where p.candidat.id = :candidatId")
    boolean estRattacheAUnPaiement(@Param("candidatId") Long candidatId);

    @Query("select case when count(e) > 0 then true else false end "
            + "from Examen e where e.candidat.id = :candidatId")
    boolean estRattacheAUnExamen(@Param("candidatId") Long candidatId);
}
