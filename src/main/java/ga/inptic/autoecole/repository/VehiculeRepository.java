package ga.inptic.autoecole.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Vehicule;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    Page<Vehicule> findByImmatriculationContainingIgnoreCaseOrModeleContainingIgnoreCase(
            String immatriculation, String modele, Pageable pageable);

    boolean existsByImmatriculationIgnoreCase(String immatriculation);

    boolean existsByImmatriculationIgnoreCaseAndIdNot(String immatriculation, Long id);
}
