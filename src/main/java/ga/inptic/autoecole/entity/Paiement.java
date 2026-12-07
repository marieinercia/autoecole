package ga.inptic.autoecole.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Paiement effectué par un candidat. */
@Entity
@Table(name = "paiements")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le montant du paiement est obligatoire.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @NotNull(message = "La date et l'heure du paiement sont obligatoires.")
    @Column(nullable = false)
    private LocalDateTime datePaiement;

    @NotBlank(message = "Le mode de paiement est obligatoire.")
    @Size(max = 50, message = "Le mode de paiement ne peut pas dépasser 50 caractères.")
    @Column(nullable = false, length = 50)
    private String mode;

    @NotBlank(message = "Le numéro de reçu est obligatoire.")
    @Size(max = 50, message = "Le numéro de reçu ne peut pas dépasser 50 caractères.")
    @Column(nullable = false, unique = true, length = 50)
    private String numeroRecu;

    @NotNull(message = "Le candidat est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;

    public Paiement() {
    }

    public Paiement(BigDecimal montant, LocalDateTime datePaiement, String mode,
            String numeroRecu, Candidat candidat) {
        this.montant = montant;
        this.datePaiement = datePaiement;
        this.mode = mode;
        this.numeroRecu = numeroRecu;
        this.candidat = candidat;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getNumeroRecu() {
        return numeroRecu;
    }

    public void setNumeroRecu(String numeroRecu) {
        this.numeroRecu = numeroRecu;
    }

    public Candidat getCandidat() {
        return candidat;
    }

    public void setCandidat(Candidat candidat) {
        this.candidat = candidat;
    }
}
