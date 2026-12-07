package ga.inptic.autoecole.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ga.inptic.autoecole.entity.Paiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
}
