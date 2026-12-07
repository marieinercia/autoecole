package ga.inptic.autoecole.dto;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Données du formulaire de création et de modification d'une séance de code. */
public class SeanceCodeForm {

    private Long id;

    @NotNull(message = "La date et l'heure de la séance sont obligatoires.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateHeure;

    @NotBlank(message = "Le thème de la séance est obligatoire.")
    @Size(max = 200, message = "Le thème ne peut pas dépasser 200 caractères.")
    private String theme;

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
