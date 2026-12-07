package ga.inptic.autoecole.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Moniteur;

public interface MoniteurRepository extends JpaRepository<Moniteur, Long> {

    Page<Moniteur> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
            String nom, String prenom, Pageable pageable);

    boolean existsByUtilisateur_Id(Long utilisateurId);
}
