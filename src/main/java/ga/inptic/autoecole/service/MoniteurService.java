package ga.inptic.autoecole.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.dto.MoniteurForm;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.Role;
import ga.inptic.autoecole.entity.Utilisateur;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.LeconConduiteRepository;
import ga.inptic.autoecole.repository.MoniteurRepository;
import ga.inptic.autoecole.repository.UtilisateurRepository;

/** Applique les règles métier des moniteurs et de leurs comptes associés. */
@Service
@Transactional
public class MoniteurService {

    private final MoniteurRepository moniteurRepository;
    private final LeconConduiteRepository leconConduiteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JournalService journalService;

    public MoniteurService(MoniteurRepository moniteurRepository,
            LeconConduiteRepository leconConduiteRepository,
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JournalService journalService) {
        this.moniteurRepository = moniteurRepository;
        this.leconConduiteRepository = leconConduiteRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.journalService = journalService;
    }

    @Transactional(readOnly = true)
    public Page<Moniteur> lister(String motCle, String tri, String direction, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        String champTri = "prenom".equalsIgnoreCase(tri) ? "prenom" : "nom";
        Sort.Direction sens = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille, Sort.by(sens, champTri));

        return moniteurRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
                terme, terme, pagination);
    }

    @Transactional(readOnly = true)
    public Moniteur trouverParId(Long id) {
        return moniteurRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Moniteur introuvable"));
    }

    public Moniteur creer(MoniteurForm formulaire) {
        Moniteur moniteur = new Moniteur(
                formulaire.getNom(),
                formulaire.getPrenom(),
                formulaire.getTelephone(),
                formulaire.isActif(),
                creerCompteSiDemande(formulaire));

        Moniteur moniteurEnregistre = moniteurRepository.save(moniteur);
        journalService.enregistrer("Création moniteur id=" + moniteurEnregistre.getId()
                + " nom=" + moniteurEnregistre.getNom()
                + " prénom=" + moniteurEnregistre.getPrenom());
        return moniteurEnregistre;
    }

    public Moniteur modifier(Long id, MoniteurForm formulaire) {
        Moniteur moniteur = trouverParId(id);
        moniteur.setNom(formulaire.getNom());
        moniteur.setPrenom(formulaire.getPrenom());
        moniteur.setTelephone(formulaire.getTelephone());
        moniteur.setActif(formulaire.isActif());

        Moniteur moniteurEnregistre = moniteurRepository.save(moniteur);
        journalService.enregistrer("Modification moniteur id=" + id
                + " nom=" + moniteurEnregistre.getNom()
                + " prénom=" + moniteurEnregistre.getPrenom());
        return moniteurEnregistre;
    }

    public void supprimer(Long id) {
        Moniteur moniteur = trouverParId(id);
        if (leconConduiteRepository.existsByMoniteur(moniteur)) {
            throw new RegleGestionException(
                    "Impossible de supprimer ce moniteur : des leçons lui sont rattachées");
        }

        Utilisateur utilisateur = moniteur.getUtilisateur();
        moniteurRepository.delete(moniteur);
        if (utilisateur != null) {
            utilisateurRepository.delete(utilisateur);
        }
        journalService.enregistrer("Suppression moniteur id=" + id
                + " nom=" + moniteur.getNom()
                + " prénom=" + moniteur.getPrenom());
    }

    private Utilisateur creerCompteSiDemande(MoniteurForm formulaire) {
        String email = formulaire.getEmailConnexion();
        String motDePasse = formulaire.getMotDePasse();
        boolean emailRenseigne = email != null && !email.isBlank();
        boolean motDePasseRenseigne = motDePasse != null && !motDePasse.isEmpty();

        if (!emailRenseigne && !motDePasseRenseigne) {
            return null;
        }
        if (!emailRenseigne || !motDePasseRenseigne) {
            throw new RegleGestionException(
                    "Renseignez l'adresse e-mail et le mot de passe pour créer un compte");
        }
        if (motDePasse.length() < 8) {
            throw new RegleGestionException("Le mot de passe doit contenir au moins 8 caractères");
        }

        email = email.trim();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new RegleGestionException("Cette adresse e-mail existe déjà");
        }

        Utilisateur utilisateur = new Utilisateur(
                formulaire.getPrenom() + " " + formulaire.getNom(),
                email,
                passwordEncoder.encode(motDePasse),
                Role.MONITEUR,
                true);
        return utilisateurRepository.save(utilisateur);
    }
}
