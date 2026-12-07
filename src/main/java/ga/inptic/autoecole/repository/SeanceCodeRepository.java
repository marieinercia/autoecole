package ga.inptic.autoecole.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.SeanceCode;

public interface SeanceCodeRepository extends JpaRepository<SeanceCode, Long> {

    Page<SeanceCode> findByThemeContainingIgnoreCase(String theme, Pageable pageable);
}
