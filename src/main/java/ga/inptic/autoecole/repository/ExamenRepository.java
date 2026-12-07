package ga.inptic.autoecole.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ga.inptic.autoecole.entity.Examen;
import ga.inptic.autoecole.entity.ResultatExamen;
import ga.inptic.autoecole.entity.TypeExamen;

public interface ExamenRepository extends JpaRepository<Examen, Long> {

    @Query(value = "select e from Examen e join e.candidat c "
            + "where (:motCle = '' or "
            + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%'))) ",
            countQuery = "select count(e) from Examen e join e.candidat c "
                    + "where (:motCle = '' or "
                    + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%')))")
    Page<Examen> rechercher(@Param("motCle") String motCle, Pageable pageable);

    boolean existsByCandidat_IdAndTypeAndResultat(
            Long candidatId, TypeExamen type, ResultatExamen resultat);
}
