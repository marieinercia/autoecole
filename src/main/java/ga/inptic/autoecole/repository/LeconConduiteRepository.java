package ga.inptic.autoecole.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.LeconConduite;

public interface LeconConduiteRepository extends JpaRepository<LeconConduite, Long> {
}
