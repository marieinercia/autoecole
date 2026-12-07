package ga.inptic.autoecole.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.entity.Vehicule;

public interface LeconConduiteRepository extends JpaRepository<LeconConduite, Long> {

    boolean existsByVehicule(Vehicule vehicule);

    boolean existsByMoniteur(Moniteur moniteur);

    @Query(value = "select l from LeconConduite l "
            + "join l.candidat c join l.moniteur m join l.vehicule v "
            + "where (:motCle = '' or "
            + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
            + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%')) or "
            + "lower(m.nom) like lower(concat('%', :motCle, '%')) or "
            + "lower(m.prenom) like lower(concat('%', :motCle, '%')) or "
            + "lower(v.immatriculation) like lower(concat('%', :motCle, '%'))) "
            + "and (:statut is null or l.statut = :statut) "
            + "and (:candidatId is null or c.id = :candidatId) "
            + "and (:moniteurId is null or m.id = :moniteurId) "
            + "and (:vehiculeId is null or v.id = :vehiculeId) "
            + "and (:dateDebut is null or l.dateHeureDebut >= :dateDebut) "
            + "and (:dateFin is null or l.dateHeureDebut < :dateFin)",
            countQuery = "select count(l) from LeconConduite l "
                    + "join l.candidat c join l.moniteur m join l.vehicule v "
                    + "where (:motCle = '' or "
                    + "lower(c.nom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.prenom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(c.numeroDossier) like lower(concat('%', :motCle, '%')) or "
                    + "lower(m.nom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(m.prenom) like lower(concat('%', :motCle, '%')) or "
                    + "lower(v.immatriculation) like lower(concat('%', :motCle, '%'))) "
                    + "and (:statut is null or l.statut = :statut) "
                    + "and (:candidatId is null or c.id = :candidatId) "
                    + "and (:moniteurId is null or m.id = :moniteurId) "
                    + "and (:vehiculeId is null or v.id = :vehiculeId) "
                    + "and (:dateDebut is null or l.dateHeureDebut >= :dateDebut) "
                    + "and (:dateFin is null or l.dateHeureDebut < :dateFin)")
    Page<LeconConduite> listerAvecFiltres(
            @Param("motCle") String motCle,
            @Param("statut") StatutLecon statut,
            @Param("candidatId") Long candidatId,
            @Param("moniteurId") Long moniteurId,
            @Param("vehiculeId") Long vehiculeId,
            @Param("dateDebut") LocalDateTime dateDebut,
            @Param("dateFin") LocalDateTime dateFin,
            Pageable pageable);

    List<LeconConduite> findByMoniteur_Utilisateur_EmailOrderByDateHeureDebutAsc(String email);

    List<LeconConduite> findByMoniteur_IdOrderByDateHeureDebutAsc(Long moniteurId);

    List<LeconConduite> findByMoniteur_IdAndStatut(Long moniteurId, StatutLecon statut);

    List<LeconConduite> findByVehicule_IdAndStatut(Long vehiculeId, StatutLecon statut);

    List<LeconConduite> findByCandidat_IdAndStatut(Long candidatId, StatutLecon statut);

    boolean existsByCandidat_Id(Long candidatId);
}
