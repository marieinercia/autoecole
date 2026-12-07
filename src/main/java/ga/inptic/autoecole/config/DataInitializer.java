package ga.inptic.autoecole.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.Role;
import ga.inptic.autoecole.entity.Utilisateur;
import ga.inptic.autoecole.repository.MoniteurRepository;
import ga.inptic.autoecole.repository.UtilisateurRepository;

/** Crée les comptes de test manquants au démarrage. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final MoniteurRepository moniteurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String motDePasseTest;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
            MoniteurRepository moniteurRepository,
            PasswordEncoder passwordEncoder,
            @Value("${autoecole.comptes-test.mot-de-passe}") String motDePasseTest) {
        this.utilisateurRepository = utilisateurRepository;
        this.moniteurRepository = moniteurRepository;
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
}
