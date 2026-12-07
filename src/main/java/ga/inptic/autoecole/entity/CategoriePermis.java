package ga.inptic.autoecole.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Catégorie de permis proposée par l'auto-école. */
@Entity
@Table(name = "categories_permis")
public class CategoriePermis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le code de la catégorie est obligatoire.")
    @Size(max = 20, message = "Le code ne peut pas dépasser 20 caractères.")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank(message = "Le libellé de la catégorie est obligatoire.")
    @Size(max = 100, message = "Le libellé ne peut pas dépasser 100 caractères.")
    @Column(nullable = false, length = 100)
    private String libelle;

    @NotNull(message = "Le nombre minimal d'heures de conduite est obligatoire.")
    @Column(nullable = false)
    private int heuresConduiteMin;

    @NotNull(message = "Les frais de formation sont obligatoires.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fraisFormation;

    public CategoriePermis() {
    }

    public CategoriePermis(String code, String libelle, int heuresConduiteMin, BigDecimal fraisFormation) {
        this.code = code;
        this.libelle = libelle;
        this.heuresConduiteMin = heuresConduiteMin;
        this.fraisFormation = fraisFormation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public int getHeuresConduiteMin() {
        return heuresConduiteMin;
    }

    public void setHeuresConduiteMin(int heuresConduiteMin) {
        this.heuresConduiteMin = heuresConduiteMin;
    }

    public BigDecimal getFraisFormation() {
        return fraisFormation;
    }

    public void setFraisFormation(BigDecimal fraisFormation) {
        this.fraisFormation = fraisFormation;
    }
}
