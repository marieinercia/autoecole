package ga.inptic.autoecole.dto;

import java.time.LocalDate;

import ga.inptic.autoecole.entity.StatutCandidat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Données du formulaire de création et de modification d'un candidat. */
public class CandidatForm {

    private Long id;

    @Size(max = 50, message = "Le numéro de dossier ne peut pas dépasser 50 caractères.")
    private String numeroDossier;

    @NotBlank(message = "Le nom du candidat est obligatoire.")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom du candidat est obligatoire.")
    @Size(max = 100, message = "Le prénom ne peut pas dépasser 100 caractères.")
    private String prenom;

    @NotNull(message = "La date de naissance est obligatoire.")
    private LocalDate dateNaissance;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Size(max = 30, message = "Le téléphone ne peut pas dépasser 30 caractères.")
    private String telephone;

    private LocalDate dateInscription;

    @NotNull(message = "Le statut du candidat est obligatoire.")
    private StatutCandidat statut = StatutCandidat.EN_ATTENTE;

    @NotNull(message = "La catégorie de permis est obligatoire.")
    private Long categoriePermisId;

    @Email(message = "L'adresse e-mail de connexion doit être valide.")
    @Size(max = 254, message = "L'adresse e-mail ne peut pas dépasser 254 caractères.")
    private String emailConnexion;

    @Pattern(regexp = "^$|^.{8,}$", message = "Le mot de passe doit contenir au moins 8 caractères.")
    private String motDePasse;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroDossier() {
        return numeroDossier;
    }

    public void setNumeroDossier(String numeroDossier) {
        this.numeroDossier = numeroDossier;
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

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public StatutCandidat getStatut() {
        return statut;
    }

    public void setStatut(StatutCandidat statut) {
        this.statut = statut;
    }

    public Long getCategoriePermisId() {
        return categoriePermisId;
    }

    public void setCategoriePermisId(Long categoriePermisId) {
        this.categoriePermisId = categoriePermisId;
    }

    public String getEmailConnexion() {
        return emailConnexion;
    }

    public void setEmailConnexion(String emailConnexion) {
        this.emailConnexion = emailConnexion;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
