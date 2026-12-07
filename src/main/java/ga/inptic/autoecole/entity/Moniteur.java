package ga.inptic.autoecole.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Moniteur de conduite de l'auto-école. */
@Entity
@Table(name = "moniteurs")
public class Moniteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du moniteur est obligatoire.")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères.")
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "Le prénom du moniteur est obligatoire.")
    @Size(max = 100, message = "Le prénom ne peut pas dépasser 100 caractères.")
    @Column(nullable = false, length = 100)
    private String prenom;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Size(max = 30, message = "Le téléphone ne peut pas dépasser 30 caractères.")
    @Column(nullable = false, length = 30)
    private String telephone;

    @Column(nullable = false)
    private boolean actif;

    @OneToOne
    @JoinColumn(name = "utilisateur_id", unique = true)
    private Utilisateur utilisateur;

    public Moniteur() {
    }

    public Moniteur(String nom, String prenom, String telephone, boolean actif, Utilisateur utilisateur) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.actif = actif;
        this.utilisateur = utilisateur;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
