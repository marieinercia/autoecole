package ga.inptic.autoecole.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ga.inptic.autoecole.entity.Role;
import ga.inptic.autoecole.entity.Utilisateur;
import ga.inptic.autoecole.repository.UtilisateurRepository;

/** Crée les comptes de test manquants au démarrage. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String motDePasseTest;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            @Value("${autoecole.comptes-test.mot-de-passe}") String motDePasseTest) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.motDePasseTest = motDePasseTest;
    }

    @Override
    public void run(String... args) {
        creerCompteSiAbsent("Gérant", "gerant@autoecole.ga", Role.GERANT);
        creerCompteSiAbsent("Secrétaire", "secretaire@autoecole.ga", Role.SECRETAIRE);
        creerCompteSiAbsent("Moniteur", "moniteur@autoecole.ga", Role.MONITEUR);
        creerCompteSiAbsent("Candidat", "candidat@autoecole.ga", Role.CANDIDAT);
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
}
