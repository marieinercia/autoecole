package ga.inptic.autoecole.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/** Leçon de conduite planifiée pour un candidat. */
@Entity
@Table(name = "lecons_conduite")
public class LeconConduite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La date et l'heure de début sont obligatoires.")
    @Column(nullable = false)
    private LocalDateTime dateHeureDebut;

    @NotNull(message = "La durée de la leçon est obligatoire.")
    @Column(nullable = false)
    private int dureeMinutes;

    @NotNull(message = "Le statut de la leçon est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutLecon statut;

    @NotNull(message = "Le candidat est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;

    @NotNull(message = "Le moniteur est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "moniteur_id", nullable = false)
    private Moniteur moniteur;

    @NotNull(message = "Le véhicule est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private Vehicule vehicule;

    public LeconConduite() {
    }

    public LeconConduite(LocalDateTime dateHeureDebut, int dureeMinutes, StatutLecon statut,
            Candidat candidat, Moniteur moniteur, Vehicule vehicule) {
        this.dateHeureDebut = dateHeureDebut;
        this.dureeMinutes = dureeMinutes;
        this.statut = statut;
        this.candidat = candidat;
        this.moniteur = moniteur;
        this.vehicule = vehicule;
    }

    public LocalDateTime getDateHeureFin() {
        return dateHeureDebut.plusMinutes(dureeMinutes);
    }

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

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(int dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public StatutLecon getStatut() {
        return statut;
    }

    public void setStatut(StatutLecon statut) {
        this.statut = statut;
    }

    public Candidat getCandidat() {
        return candidat;
    }

    public void setCandidat(Candidat candidat) {
        this.candidat = candidat;
    }

    public Moniteur getMoniteur() {
        return moniteur;
    }

    public void setMoniteur(Moniteur moniteur) {
        this.moniteur = moniteur;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }
}
