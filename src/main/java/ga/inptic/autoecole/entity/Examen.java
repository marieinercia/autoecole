package ga.inptic.autoecole.entity;

import java.time.LocalDate;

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

/** Examen présenté par un candidat. */
@Entity
@Table(name = "examens")
public class Examen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le type d'examen est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeExamen type;

    @NotNull(message = "La date de l'examen est obligatoire.")
    @Column(nullable = false)
    private LocalDate dateExamen;

    @NotNull(message = "Le résultat de l'examen est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResultatExamen resultat;

    @NotNull(message = "Le candidat est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;

    public Examen() {
    }

    public Examen(TypeExamen type, LocalDate dateExamen, ResultatExamen resultat, Candidat candidat) {
        this.type = type;
        this.dateExamen = dateExamen;
        this.resultat = resultat;
        this.candidat = candidat;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public ResultatExamen getResultat() {
        return resultat;
    }

    public void setResultat(ResultatExamen resultat) {
        this.resultat = resultat;
    }

    public Candidat getCandidat() {
        return candidat;
    }

    public void setCandidat(Candidat candidat) {
        this.candidat = candidat;
    }
}
