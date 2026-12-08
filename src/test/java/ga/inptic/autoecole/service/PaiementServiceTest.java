package ga.inptic.autoecole.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.CategoriePermis;
import ga.inptic.autoecole.entity.Paiement;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.PaiementRepository;

class PaiementServiceTest {

    private PaiementRepository paiementRepository;
    private CandidatRepository candidatRepository;
    private JournalService journalService;
    private PaiementService service;

    @BeforeEach
    void setUp() {
        paiementRepository = mock(PaiementRepository.class);
        candidatRepository = mock(CandidatRepository.class);
        journalService = mock(JournalService.class);
        service = new PaiementService(paiementRepository, candidatRepository, journalService);
    }

    @Test
    void refuseUnPaiementSuperieurAuResteARegler() {
        CategoriePermis categorie = new CategoriePermis("B", "Permis B", 20, new BigDecimal("100.00"));
        Candidat candidat = new Candidat();
        candidat.setId(1L);
        candidat.setCategoriePermis(categorie);
        Paiement paiement = new Paiement(new BigDecimal("21.00"), LocalDateTime.now(),
                "Espèces", "", candidat);
        when(candidatRepository.findById(1L)).thenReturn(Optional.of(candidat));
        when(paiementRepository.existsByNumeroRecuIgnoreCase(org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(false);
        when(paiementRepository.sommeParCandidatHorsPaiement(1L, null))
                .thenReturn(new BigDecimal("80.00"));

        assertThrows(RegleGestionException.class, () -> service.enregistrer(paiement));

        verifyNoInteractions(journalService);
    }

    @Test
    void valideLInscriptionApresLePremierAcompte() {
        CategoriePermis categorie = new CategoriePermis("B", "Permis B", 20, new BigDecimal("100.00"));
        Candidat candidat = new Candidat();
        candidat.setId(1L);
        candidat.setCategoriePermis(categorie);
        candidat.setStatut(ga.inptic.autoecole.entity.StatutCandidat.EN_ATTENTE);
        Paiement paiement = new Paiement(new BigDecimal("30.00"), LocalDateTime.now(),
                "Espèces", "", candidat);

        when(candidatRepository.findById(1L)).thenReturn(Optional.of(candidat));
        when(paiementRepository.existsByNumeroRecuIgnoreCase(org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(false);
        when(paiementRepository.sommeParCandidatHorsPaiement(1L, null))
                .thenReturn(null);
        when(paiementRepository.save(paiement)).thenAnswer(invocation -> invocation.getArgument(0));
        when(paiementRepository.sommeParCandidatHorsPaiement(1L, null))
                .thenReturn(new BigDecimal("30.00"));

        service = new PaiementService(paiementRepository, candidatRepository, journalService, 30);
        service.enregistrer(paiement);

        assertEquals(ga.inptic.autoecole.entity.StatutCandidat.INSCRIT, candidat.getStatut());
        org.mockito.Mockito.verify(candidatRepository).save(candidat);
    }
}
