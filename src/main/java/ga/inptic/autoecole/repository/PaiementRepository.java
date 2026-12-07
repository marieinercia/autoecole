package ga.inptic.autoecole.repository;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ga.inptic.autoecole.entity.Paiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    @Query(value = "select p from Paiement p join p.candidat c "
            + "where (:motCle = '' or "
            + "lower(p.numeroRecu) like lower(concat('%', :motCle, '%')) or "
            + "lower(p.mode) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%'))) "
            + "and (:candidatId is null or c.id = :candidatId)",
            countQuery = "select count(p) from Paiement p join p.candidat c "
                    + "where (:motCle = '' or "
                    + "lower(p.numeroRecu) like lower(concat('%', :motCle, '%')) or "
                    + "lower(p.mode) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%'))) "
                    + "and (:candidatId is null or c.id = :candidatId)")
    Page<Paiement> listerAvecFiltres(
            @Param("motCle") String motCle,
            @Param("candidatId") Long candidatId,
            Pageable pageable);

    boolean existsByNumeroRecuIgnoreCase(String numeroRecu);

    boolean existsByNumeroRecuIgnoreCaseAndIdNot(String numeroRecu, Long id);

    @Query("select sum(p.montant) from Paiement p "
            + "where p.candidat.id = :candidatId "
            + "and (:paiementId is null or p.id <> :paiementId)")
    BigDecimal sommeParCandidatHorsPaiement(
            @Param("candidatId") Long candidatId,
            @Param("paiementId") Long paiementId);
}
