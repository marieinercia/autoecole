package ga.inptic.autoecole.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Données du formulaire de création et de modification d'un paiement. */
public class PaiementForm {

    private Long id;

    @NotNull(message = "Le montant du paiement est obligatoire.")
    @DecimalMin(value = "0.00", inclusive = false, message = "Le montant doit être supérieur à zéro.")
    private BigDecimal montant;

    @NotNull(message = "La date et l'heure du paiement sont obligatoires.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime datePaiement;

    @NotBlank(message = "Le mode de paiement est obligatoire.")
    @Size(max = 50, message = "Le mode de paiement ne peut pas dépasser 50 caractères.")
    private String mode;

    @Size(max = 50, message = "Le numéro de reçu ne peut pas dépasser 50 caractères.")
    private String numeroRecu;

    @NotNull(message = "Le candidat est obligatoire.")
    private Long candidatId;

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

    public Long getCandidatId() {
        return candidatId;
    }

    public void setCandidatId(Long candidatId) {
        this.candidatId = candidatId;
    }
}
