package ga.inptic.autoecole.dto;

import java.time.LocalDate;

import ga.inptic.autoecole.entity.TypeExamen;
import jakarta.validation.constraints.NotNull;

/** Données du formulaire d'inscription à un examen. */
public class ExamenForm {

    @NotNull(message = "Le type d'examen est obligatoire.")
    private TypeExamen type;

    @NotNull(message = "La date de l'examen est obligatoire.")
    private LocalDate dateExamen;

    @NotNull(message = "Le candidat est obligatoire.")
    private Long candidatId;

    public TypeExamen getType() {
        return type;
    }

    public void setType(TypeExamen type) {
        this.type = type;
    }

    public LocalDate getDateExamen() {
        return dateExamen;
    }

    public void setDateExamen(LocalDate dateExamen) {
        this.dateExamen = dateExamen;
    }

    public Long getCandidatId() {
        return candidatId;
    }

    public void setCandidatId(Long candidatId) {
        this.candidatId = candidatId;
    }
}
