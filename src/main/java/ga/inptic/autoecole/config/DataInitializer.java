package ga.inptic.autoecole.config;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.Role;
import ga.inptic.autoecole.entity.StatutCandidat;
import ga.inptic.autoecole.entity.Utilisateur;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.CategoriePermisRepository;
import ga.inptic.autoecole.repository.MoniteurRepository;
import ga.inptic.autoecole.repository.UtilisateurRepository;

/** Crée les comptes de test manquants au démarrage. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final MoniteurRepository moniteurRepository;
    private final CandidatRepository candidatRepository;
    private final CategoriePermisRepository categoriePermisRepository;
    private final PasswordEncoder passwordEncoder;
    private final String motDePasseTest;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
            MoniteurRepository moniteurRepository,
            CandidatRepository candidatRepository,
            CategoriePermisRepository categoriePermisRepository,
            PasswordEncoder passwordEncoder,
            @Value("${autoecole.comptes-test.mot-de-passe}") String motDePasseTest) {
        this.utilisateurRepository = utilisateurRepository;
        this.moniteurRepository = moniteurRepository;
        this.candidatRepository = candidatRepository;
        this.categoriePermisRepository = categoriePermisRepository;
        this.passwordEncoder = passwordEncoder;
        this.motDePasseTest = motDePasseTest;
    }

    @Override
    public void run(String... args) {
        creerCompteSiAbsent("Gérant", "gerant@autoecole.ga", Role.GERANT);
        creerCompteSiAbsent("Secrétaire", "secretaire@autoecole.ga", Role.SECRETAIRE);
        creerCompteSiAbsent("Moniteur", "moniteur@autoecole.ga", Role.MONITEUR);
        creerCompteSiAbsent("Candidat", "candidat@autoecole.ga", Role.CANDIDAT);
        creerMoniteurTestSiAbsent();
        creerCandidatTestSiAbsent();
    }

    private void creerCompteSiAbsent(String nomComplet, String email, Role role) {
        if (!utilisateurRepository.existsByEmail(email)) {
            Utilisateur utilisateur = new Utilisateur(
                    nomComplet,
                    email,
                    passwordEncoder.encode(motDePasseTest),
                    role,
                    true);
            utilisateurRepository.save(utilisateur);
        }
    }

    private void creerMoniteurTestSiAbsent() {
        Utilisateur utilisateur = utilisateurRepository.findByEmail("moniteur@autoecole.ga")
                .orElseThrow(() -> new IllegalStateException("Le compte de test du moniteur est introuvable."));

        if (!moniteurRepository.existsByUtilisateur_Id(utilisateur.getId())) {
            Moniteur moniteur = new Moniteur("Moniteur", "Test", "00000000", true, utilisateur);
            moniteurRepository.save(moniteur);
        }
    }

    private void creerCandidatTestSiAbsent() {
        Utilisateur utilisateur = utilisateurRepository.findByEmail("candidat@autoecole.ga")
                .orElseThrow(() -> new IllegalStateException("Le compte de test du candidat est introuvable."));

        boolean candidatDejaRattache = candidatRepository.findAll().stream()
                .anyMatch(candidat -> candidat.getUtilisateur() != null
                        && candidat.getUtilisateur().getId().equals(utilisateur.getId()));
        if (candidatDejaRattache) {
            return;
        }

        CategoriePermis categorie = categoriePermisRepository.findAll(Sort.by("code")).stream()
                .findFirst()
                .orElse(null);
        if (categorie == null) {
            LOGGER.warn("Le candidat de démonstration n'a pas été créé : aucune catégorie de permis n'est disponible.");
            return;
        }

        String numeroDossier = "DEMO-0001";
        int sequence = 2;
        while (candidatRepository.existsByNumeroDossierIgnoreCase(numeroDossier)) {
            numeroDossier = String.format("DEMO-%04d", sequence++);
        }

        Candidat candidat = new Candidat(numeroDossier, "Candidat", "Démonstration",
                LocalDate.of(2000, 1, 1), "00000000", LocalDate.now(),
                StatutCandidat.EN_ATTENTE, categorie, utilisateur);
        candidatRepository.save(candidat);
    }
}
