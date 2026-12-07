package ga.inptic.autoecole.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

/** Participation d'un candidat à une séance de code. */
@Entity
@Table(name = "participations_code",
        uniqueConstraints = @UniqueConstraint(columnNames = {"seance_code_id", "candidat_id"}))
public class ParticipationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private boolean present;

    private Integer score;

    @NotNull(message = "La séance de code est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seance_code_id", nullable = false)
    private SeanceCode seanceCode;

    @NotNull(message = "Le candidat est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;

    public ParticipationCode() {
    }

    public ParticipationCode(boolean present, Integer score, SeanceCode seanceCode, Candidat candidat) {
        this.present = present;
        this.score = score;
        this.seanceCode = seanceCode;
        this.candidat = candidat;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isPresent() {
        return present;
    }

    public void setPresent(boolean present) {
        this.present = present;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public SeanceCode getSeanceCode() {
        return seanceCode;
    }

    public void setSeanceCode(SeanceCode seanceCode) {
        this.seanceCode = seanceCode;
    }

    public Candidat getCandidat() {
        return candidat;
    }

    public void setCandidat(Candidat candidat) {
        this.candidat = candidat;
    }
}
