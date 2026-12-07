package ga.inptic.autoecole.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.entity.StatutCandidat;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.CategoriePermisRepository;

class CandidatServiceTest {

    private CandidatRepository candidatRepository;
    private CategoriePermisRepository categoriePermisRepository;
    private JournalService journalService;
    private CandidatService service;

    @BeforeEach
    void setUp() {
        candidatRepository = mock(CandidatRepository.class);
        categoriePermisRepository = mock(CategoriePermisRepository.class);
        journalService = mock(JournalService.class);
        service = new CandidatService(candidatRepository, categoriePermisRepository, journalService);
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
        when(candidatRepository.save(candidat)).thenAnswer(invocation -> invocation.getArgument(0));

        Candidat resultat = service.enregistrer(candidat);

        assertEquals("DOS-" + LocalDate.now().getYear() + "-0001", resultat.getNumeroDossier());
        assertEquals(LocalDate.now(), resultat.getDateInscription());
    }
}
