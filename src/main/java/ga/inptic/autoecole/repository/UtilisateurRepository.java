package ga.inptic.autoecole.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);
}
