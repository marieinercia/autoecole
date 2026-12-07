package ga.inptic.autoecole.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Séance de formation au code de la route. */
@Entity
@Table(name = "seances_code")
public class SeanceCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La date et l'heure de la séance sont obligatoires.")
    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @NotBlank(message = "Le thème de la séance est obligatoire.")
    @Size(max = 200, message = "Le thème ne peut pas dépasser 200 caractères.")
    @Column(nullable = false, length = 200)
    private String theme;

    public SeanceCode() {
    }

    public SeanceCode(LocalDateTime dateHeure, String theme) {
        this.dateHeure = dateHeure;
        this.theme = theme;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }
}
