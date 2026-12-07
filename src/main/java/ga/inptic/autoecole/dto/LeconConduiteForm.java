package ga.inptic.autoecole.dto;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import ga.inptic.autoecole.entity.StatutLecon;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Données du formulaire de création et de modification d'une leçon. */
public class LeconConduiteForm {

    private Long id;

    @NotNull(message = "La date et l'heure de début sont obligatoires.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateHeureDebut;

    @NotNull(message = "La durée de la leçon est obligatoire.")
    @Min(value = 1, message = "La durée doit être strictement positive.")
    private Integer dureeMinutes;

    @NotNull(message = "Le statut de la leçon est obligatoire.")
    private StatutLecon statut = StatutLecon.PLANIFIEE;

    @NotNull(message = "Le candidat est obligatoire.")
    private Long candidatId;

    @NotNull(message = "Le moniteur est obligatoire.")
    private Long moniteurId;

    @NotNull(message = "Le véhicule est obligatoire.")
    private Long vehiculeId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateHeureDebut() {
        return dateHeureDebut;
    }

    public void setDateHeureDebut(LocalDateTime dateHeureDebut) {
        this.dateHeureDebut = dateHeureDebut;
    }

    public Integer getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(Integer dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public StatutLecon getStatut() {
        return statut;
    }

    public void setStatut(StatutLecon statut) {
        this.statut = statut;
    }

    public Long getCandidatId() {
        return candidatId;
    }

    public void setCandidatId(Long candidatId) {
        this.candidatId = candidatId;
    }

    public Long getMoniteurId() {
        return moniteurId;
    }

    public void setMoniteurId(Long moniteurId) {
        this.moniteurId = moniteurId;
    }

    public Long getVehiculeId() {
        return vehiculeId;
    }

    public void setVehiculeId(Long vehiculeId) {
        this.vehiculeId = vehiculeId;
    }
}
