package ga.inptic.autoecole.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Candidat;

public interface CandidatRepository extends JpaRepository<Candidat, Long> {

    boolean existsByCategoriePermis_Id(Long categoriePermisId);
}
