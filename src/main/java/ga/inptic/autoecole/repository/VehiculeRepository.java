package ga.inptic.autoecole.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Vehicule;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
}
