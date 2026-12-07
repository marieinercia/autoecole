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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dossier d'un candidat inscrit à l'auto-école. */
@Entity
@Table(name = "candidats")
public class Candidat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le numéro de dossier est obligatoire.")
    @Size(max = 50, message = "Le numéro de dossier ne peut pas dépasser 50 caractères.")
    @Column(nullable = false, unique = true, length = 50)
    private String numeroDossier;

    @NotBlank(message = "Le nom du candidat est obligatoire.")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères.")
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "Le prénom du candidat est obligatoire.")
    @Size(max = 100, message = "Le prénom ne peut pas dépasser 100 caractères.")
    @Column(nullable = false, length = 100)
    private String prenom;

    @NotNull(message = "La date de naissance est obligatoire.")
    @Column(nullable = false)
    private LocalDate dateNaissance;

    @NotBlank(message = "Le numéro de téléphone est obligatoire.")
    @Size(max = 30, message = "Le téléphone ne peut pas dépasser 30 caractères.")
    @Column(nullable = false, length = 30)
    private String telephone;

    @NotNull(message = "La date d'inscription est obligatoire.")
    @Column(nullable = false)
    private LocalDate dateInscription;

    @NotNull(message = "Le statut du candidat est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCandidat statut;

    @NotNull(message = "La catégorie de permis est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_permis_id", nullable = false)
    private CategoriePermis categoriePermis;

    @OneToOne
    @JoinColumn(name = "utilisateur_id", unique = true)
    private Utilisateur utilisateur;

    public Candidat() {
    }

    public Candidat(String numeroDossier, String nom, String prenom, LocalDate dateNaissance,
            String telephone, LocalDate dateInscription, StatutCandidat statut,
            CategoriePermis categoriePermis, Utilisateur utilisateur) {
        this.numeroDossier = numeroDossier;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.dateInscription = dateInscription;
        this.statut = statut;
        this.categoriePermis = categoriePermis;
        this.utilisateur = utilisateur;
    }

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

    public CategoriePermis getCategoriePermis() {
        return categoriePermis;
    }

    public void setCategoriePermis(CategoriePermis categoriePermis) {
        this.categoriePermis = categoriePermis;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
