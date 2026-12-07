package ga.inptic.autoecole.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.Vehicule;

public interface LeconConduiteRepository extends JpaRepository<LeconConduite, Long> {

    boolean existsByVehicule(Vehicule vehicule);

    boolean existsByMoniteur(Moniteur moniteur);
}
