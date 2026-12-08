package ga.inptic.autoecole.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ga.inptic.autoecole.entity.ParticipationCode;

public interface ParticipationCodeRepository extends JpaRepository<ParticipationCode, Long> {

    List<ParticipationCode> findByCandidat_IdOrderBySeanceCode_DateHeureAsc(Long candidatId);

    Optional<ParticipationCode> findBySeanceCode_IdAndCandidat_Id(Long seanceCodeId, Long candidatId);

    boolean existsBySeanceCode_IdAndCandidat_Id(Long seanceCodeId, Long candidatId);

    boolean existsBySeanceCode_Id(Long seanceCodeId);

    @Query(value = "select p from ParticipationCode p join p.candidat c "
            + "where p.seanceCode.id = :seanceCodeId "
            + "and (:motCle = '' or "
            + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%')))",
            countQuery = "select count(p) from ParticipationCode p join p.candidat c "
                    + "where p.seanceCode.id = :seanceCodeId "
                    + "and (:motCle = '' or "
                    + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%')))")
    Page<ParticipationCode> rechercherPourSeance(
            @Param("seanceCodeId") Long seanceCodeId,
            @Param("motCle") String motCle,
            Pageable pageable);
}
