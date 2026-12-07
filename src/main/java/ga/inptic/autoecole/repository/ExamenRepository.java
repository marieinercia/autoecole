package ga.inptic.autoecole.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Examen;

public interface ExamenRepository extends JpaRepository<Examen, Long> {
}
