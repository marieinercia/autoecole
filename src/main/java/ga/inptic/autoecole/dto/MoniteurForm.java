package ga.inptic.autoecole.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Données du formulaire de création et de modification d'un moniteur. */
public class MoniteurForm {

    @NotBlank(message = "Le nom du moniteur est obligatoire.")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom du moniteur est obligatoire.")
    @Size(max = 100, message = "Le prénom ne peut pas dépasser 100 caractères.")
    private String prenom;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Size(max = 30, message = "Le téléphone ne peut pas dépasser 30 caractères.")
    private String telephone;

    private boolean actif = true;

    @Email(message = "L'adresse e-mail de connexion doit être valide.")
    @Size(max = 254, message = "L'adresse e-mail ne peut pas dépasser 254 caractères.")
    private String emailConnexion;

    @Pattern(regexp = "^$|^.{8,}$", message = "Le mot de passe doit contenir au moins 8 caractères.")
    private String motDePasse;

    public MoniteurForm() {
    }

    public MoniteurForm(String nom, String prenom, String telephone, boolean actif,
            String emailConnexion, String motDePasse) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.actif = actif;
        this.emailConnexion = emailConnexion;
        this.motDePasse = motDePasse;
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
