package ga.inptic.autoecole.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.EtatVehicule;
import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.entity.Utilisateur;
import ga.inptic.autoecole.entity.Vehicule;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.LeconConduiteRepository;
import ga.inptic.autoecole.repository.MoniteurRepository;
import ga.inptic.autoecole.repository.VehiculeRepository;

class LeconConduiteServiceTest {

    private LeconConduiteRepository leconRepository;
    private CandidatRepository candidatRepository;
    private MoniteurRepository moniteurRepository;
    private VehiculeRepository vehiculeRepository;
    private JournalService journalService;
    private LeconConduiteService service;
    private Candidat candidat;
    private Moniteur moniteur;
    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        leconRepository = mock(LeconConduiteRepository.class);
        candidatRepository = mock(CandidatRepository.class);
        moniteurRepository = mock(MoniteurRepository.class);
        vehiculeRepository = mock(VehiculeRepository.class);
        journalService = mock(JournalService.class);
        service = new LeconConduiteService(leconRepository, candidatRepository,
                moniteurRepository, vehiculeRepository, journalService);

        candidat = new Candidat();
        candidat.setId(1L);
        moniteur = new Moniteur();
        moniteur.setId(2L);
        moniteur.setActif(true);
        vehicule = new Vehicule();
        vehicule.setId(3L);
        vehicule.setEtat(EtatVehicule.DISPONIBLE);

        when(candidatRepository.findById(1L)).thenReturn(Optional.of(candidat));
        when(moniteurRepository.findById(2L)).thenReturn(Optional.of(moniteur));
        when(vehiculeRepository.findById(3L)).thenReturn(Optional.of(vehicule));
        when(leconRepository.findByMoniteur_IdAndStatut(2L, StatutLecon.PLANIFIEE))
                .thenReturn(List.of());
        when(leconRepository.findByVehicule_IdAndStatut(3L, StatutLecon.PLANIFIEE))
                .thenReturn(List.of());
        when(leconRepository.findByCandidat_IdAndStatut(1L, StatutLecon.PLANIFIEE))
                .thenReturn(List.of());
    }

    @Test
    void refuseUnChevauchementPourUnMemeMoniteur() {
        LeconConduite leconExistante = new LeconConduite(
                LocalDateTime.now().toLocalDate().atTime(10, 0),
                60, StatutLecon.PLANIFIEE, candidat, moniteur, vehicule);
        when(leconRepository.findByMoniteur_IdAndStatut(2L, StatutLecon.PLANIFIEE))
                .thenReturn(List.of(leconExistante));

        assertThrows(RegleGestionException.class, () -> service.enregistrer(nouvelleLecon()));

        verifyNoInteractions(journalService);
    }

    @Test
    void refuseUnChevauchementPourUnMemeVehicule() {
        LeconConduite leconExistante = new LeconConduite(
                LocalDateTime.now().toLocalDate().atTime(10, 0),
                60, StatutLecon.PLANIFIEE, candidat, moniteur, vehicule);
        when(leconRepository.findByVehicule_IdAndStatut(3L, StatutLecon.PLANIFIEE))
                .thenReturn(List.of(leconExistante));

        assertThrows(RegleGestionException.class, () -> service.enregistrer(nouvelleLecon()));

        verifyNoInteractions(journalService);
    }

    @Test
    void refuseDeReplanifierUneLeconAvecUnVehiculeDevenuIndisponible() {
        LeconConduite existante = new LeconConduite(
                LocalDateTime.now().toLocalDate().atTime(10, 0),
                60, StatutLecon.PLANIFIEE, candidat, moniteur, vehicule);
        existante.setId(5L);
        when(leconRepository.findById(5L)).thenReturn(Optional.of(existante));
        vehicule.setEtat(EtatVehicule.EN_ENTRETIEN);

        LeconConduite modification = new LeconConduite(
                LocalDateTime.now().toLocalDate().atTime(11, 0),
                60, StatutLecon.PLANIFIEE, candidat, moniteur, vehicule);
        modification.setId(5L);

        assertThrows(RegleGestionException.class, () -> service.enregistrer(modification));

        verifyNoInteractions(journalService);
    }

    @Test
    void unMoniteurPeutValiderSaPropreLecon() {
        Utilisateur compte = new Utilisateur();
        compte.setEmail("moniteur@example.com");
        moniteur.setUtilisateur(compte);
        LeconConduite lecon = new LeconConduite(
                LocalDateTime.now().toLocalDate().atTime(10, 0),
                60, StatutLecon.PLANIFIEE, candidat, moniteur, vehicule);
        lecon.setId(5L);
        when(leconRepository.findById(5L)).thenReturn(Optional.of(lecon));
        when(leconRepository.save(lecon)).thenAnswer(invocation -> invocation.getArgument(0));

        LeconConduite resultat = service.validerPourMoniteur(5L, "MONITEUR@example.com");

        assertEquals(StatutLecon.EFFECTUEE, resultat.getStatut());
        verify(journalService).enregistrer(org.mockito.ArgumentMatchers.contains("EFFECTUEE"));
    }

    @Test
    void unMoniteurNePeutPasValiderLaLeconDUnAutre() {
        Utilisateur compte = new Utilisateur();
        compte.setEmail("autre@example.com");
        moniteur.setUtilisateur(compte);
        LeconConduite lecon = new LeconConduite(
                LocalDateTime.now().toLocalDate().atTime(10, 0),
                60, StatutLecon.PLANIFIEE, candidat, moniteur, vehicule);
        lecon.setId(5L);
        when(leconRepository.findById(5L)).thenReturn(Optional.of(lecon));

        assertThrows(RegleGestionException.class,
                () -> service.validerPourMoniteur(5L, "moniteur@example.com"));

        verifyNoInteractions(journalService);
    }

    private LeconConduite nouvelleLecon() {
        return new LeconConduite(LocalDateTime.now().toLocalDate().atTime(10, 30), 60,
                StatutLecon.PLANIFIEE, candidat, moniteur, vehicule);
    }
}
