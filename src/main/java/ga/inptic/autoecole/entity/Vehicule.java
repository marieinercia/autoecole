package ga.inptic.autoecole.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Véhicule utilisé pour les leçons de conduite. */
@Entity
@Table(name = "vehicules")
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'immatriculation est obligatoire.")
    @Size(max = 20, message = "L'immatriculation ne peut pas dépasser 20 caractères.")
    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @NotBlank(message = "Le modèle du véhicule est obligatoire.")
    @Size(max = 100, message = "Le modèle ne peut pas dépasser 100 caractères.")
    @Column(nullable = false, length = 100)
    private String modele;

    @NotNull(message = "L'état du véhicule est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EtatVehicule etat;

    public Vehicule() {
    }

    public Vehicule(String immatriculation, String modele, EtatVehicule etat) {
        this.immatriculation = immatriculation;
        this.modele = modele;
        this.etat = etat;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public EtatVehicule getEtat() {
        return etat;
    }

    public void setEtat(EtatVehicule etat) {
        this.etat = etat;
    }
}
