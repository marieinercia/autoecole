package ga.inptic.autoecole.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
}
