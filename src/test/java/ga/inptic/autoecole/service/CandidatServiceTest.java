package ga.inptic.autoecole.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.entity.Role;
import ga.inptic.autoecole.entity.StatutCandidat;
import ga.inptic.autoecole.entity.Utilisateur;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.CategoriePermisRepository;
import ga.inptic.autoecole.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

class CandidatServiceTest {

    private CandidatRepository candidatRepository;
    private CategoriePermisRepository categoriePermisRepository;
    private UtilisateurRepository utilisateurRepository;
    private PasswordEncoder passwordEncoder;
    private JournalService journalService;
    private CandidatService service;

    @BeforeEach
    void setUp() {
        candidatRepository = mock(CandidatRepository.class);
        categoriePermisRepository = mock(CategoriePermisRepository.class);
        utilisateurRepository = mock(UtilisateurRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        journalService = mock(JournalService.class);
        service = new CandidatService(candidatRepository, categoriePermisRepository,
                utilisateurRepository, passwordEncoder, journalService);
    }

    @Test
    void genereUnNumeroDeDossierQuandIlEstVide() {
        CategoriePermis categorie = new CategoriePermis("B", "Permis B", 20, java.math.BigDecimal.TEN);
        categorie.setId(3L);
        Candidat candidat = new Candidat("", "Doe", "Jane", LocalDate.of(2000, 1, 1),
                "0600000000", null, StatutCandidat.INSCRIT, categorie, null);
        when(categoriePermisRepository.findById(3L)).thenReturn(Optional.of(categorie));
        when(candidatRepository.existsByNumeroDossierIgnoreCase(
                "DOS-" + LocalDate.now().getYear() + "-0001")).thenReturn(false);
        when(utilisateurRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hash");
        when(utilisateurRepository.save(org.mockito.ArgumentMatchers.any(Utilisateur.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(candidatRepository.save(candidat)).thenAnswer(invocation -> invocation.getArgument(0));

        Candidat resultat = service.enregistrer(candidat, "jane@example.com", "password123");

        assertEquals("DOS-" + LocalDate.now().getYear() + "-0001", resultat.getNumeroDossier());
        assertEquals(LocalDate.now(), resultat.getDateInscription());
        assertEquals(StatutCandidat.EN_ATTENTE, resultat.getStatut());
        assertEquals(Role.CANDIDAT, resultat.getUtilisateur().getRole());
    }

    @Test
    void creeUnCompteCandidatLorsqueLesIdentifiantsSontFournis() {
        CategoriePermis categorie = new CategoriePermis("B", "Permis B", 20, java.math.BigDecimal.TEN);
        categorie.setId(3L);
        Candidat candidat = new Candidat("", "Doe", "Jane", LocalDate.of(2000, 1, 1),
                "0600000000", null, StatutCandidat.EN_ATTENTE, categorie, null);
        when(categoriePermisRepository.findById(3L)).thenReturn(Optional.of(categorie));
        when(candidatRepository.existsByNumeroDossierIgnoreCase(
                "DOS-" + LocalDate.now().getYear() + "-0001")).thenReturn(false);
        when(utilisateurRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hash");
        when(utilisateurRepository.save(org.mockito.ArgumentMatchers.any(Utilisateur.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(candidatRepository.save(candidat)).thenAnswer(invocation -> invocation.getArgument(0));

        Candidat resultat = service.enregistrer(candidat, " jane@example.com ", "password123");

        assertEquals("jane@example.com", resultat.getUtilisateur().getEmail());
        assertEquals(Role.CANDIDAT, resultat.getUtilisateur().getRole());
        assertEquals("hash", resultat.getUtilisateur().getMotDePasse());
        verify(passwordEncoder).encode("password123");
    }
}
