package ga.inptic.autoecole.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.CategoriePermis;

public interface CategoriePermisRepository extends JpaRepository<CategoriePermis, Long> {

    Page<CategoriePermis> findByCodeContainingIgnoreCaseOrLibelleContainingIgnoreCase(
            String code, String libelle, Pageable pageable);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
}
