package ga.inptic.autoecole.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.entity.Examen;
import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.ResultatExamen;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.entity.TypeExamen;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.ExamenRepository;
import ga.inptic.autoecole.repository.LeconConduiteRepository;

class ExamenServiceTest {

    private ExamenRepository examenRepository;
    private CandidatRepository candidatRepository;
    private LeconConduiteRepository leconRepository;
    private JournalService journalService;
    private ExamenService service;

    @BeforeEach
    void setUp() {
        examenRepository = mock(ExamenRepository.class);
        candidatRepository = mock(CandidatRepository.class);
        leconRepository = mock(LeconConduiteRepository.class);
        journalService = mock(JournalService.class);
        service = new ExamenService(examenRepository, candidatRepository, leconRepository, journalService);
    }

    @Test
    void refuseExamenConduiteSiLeCodeNestPasAdmis() {
        Candidat candidat = candidatAvecHeuresMinimales(10);
        when(candidatRepository.findById(1L)).thenReturn(Optional.of(candidat));
        when(examenRepository.existsByCandidat_IdAndTypeAndResultat(
                1L, TypeExamen.CONDUITE, ResultatExamen.EN_ATTENTE)).thenReturn(false);
        when(examenRepository.existsByCandidat_IdAndTypeAndResultat(
                1L, TypeExamen.CODE, ResultatExamen.ADMIS)).thenReturn(false);

        assertThrows(RegleGestionException.class, () -> service.inscrire(examenConduite(candidat)));

        verifyNoInteractions(leconRepository, journalService);
    }

    @Test
    void refuseExamenConduiteSiLesHeuresMinimalesNeSontPasAtteintes() {
        Candidat candidat = candidatAvecHeuresMinimales(10);
        when(candidatRepository.findById(1L)).thenReturn(Optional.of(candidat));
        when(examenRepository.existsByCandidat_IdAndTypeAndResultat(
                1L, TypeExamen.CONDUITE, ResultatExamen.EN_ATTENTE)).thenReturn(false);
        when(examenRepository.existsByCandidat_IdAndTypeAndResultat(
                1L, TypeExamen.CODE, ResultatExamen.ADMIS)).thenReturn(true);
        when(leconRepository.findByCandidat_IdAndStatut(1L, StatutLecon.EFFECTUEE))
                .thenReturn(List.of(new LeconConduite()));

        assertThrows(RegleGestionException.class, () -> service.inscrire(examenConduite(candidat)));

        verifyNoInteractions(journalService);
    }

    private Candidat candidatAvecHeuresMinimales(int heures) {
        CategoriePermis categorie = new CategoriePermis("B", "Permis B", heures,
                java.math.BigDecimal.TEN);
        Candidat candidat = new Candidat();
        candidat.setId(1L);
        candidat.setCategoriePermis(categorie);
        return candidat;
    }

    private Examen examenConduite(Candidat candidat) {
        return new Examen(TypeExamen.CONDUITE, LocalDate.now(), null, candidat);
    }
}
