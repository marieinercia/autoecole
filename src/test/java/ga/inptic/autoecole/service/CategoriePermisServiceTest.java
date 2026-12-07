package ga.inptic.autoecole.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.CategoriePermisRepository;

class CategoriePermisServiceTest {

    private CategoriePermisRepository categoriePermisRepository;
    private CandidatRepository candidatRepository;
    private JournalService journalService;
    private CategoriePermisService service;

    @BeforeEach
    void setUp() {
        categoriePermisRepository = mock(CategoriePermisRepository.class);
        candidatRepository = mock(CandidatRepository.class);
        journalService = mock(JournalService.class);
        service = new CategoriePermisService(categoriePermisRepository, candidatRepository, journalService);
    }

    @Test
    void refuseLaCreationQuandLeCodeExisteDeja() {
        CategoriePermis categorie = new CategoriePermis("B", "Permis B", 20, new BigDecimal("1000.00"));
        when(categoriePermisRepository.existsByCodeIgnoreCase("B")).thenReturn(true);

        assertThrows(RegleGestionException.class, () -> service.enregistrer(categorie));

        verifyNoInteractions(journalService);
    }
}
