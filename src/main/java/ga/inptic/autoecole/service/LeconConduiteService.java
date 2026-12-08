package ga.inptic.autoecole.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.entity.Candidat;
import ga.inptic.autoecole.entity.EtatVehicule;
import ga.inptic.autoecole.entity.LeconConduite;
import ga.inptic.autoecole.entity.Moniteur;
import ga.inptic.autoecole.entity.StatutLecon;
import ga.inptic.autoecole.entity.Vehicule;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.CandidatRepository;
import ga.inptic.autoecole.repository.LeconConduiteRepository;
import ga.inptic.autoecole.repository.MoniteurRepository;
import ga.inptic.autoecole.repository.VehiculeRepository;

/** Applique les règles métier de planification des leçons de conduite. */
@Service
@Transactional
public class LeconConduiteService {

    private final LeconConduiteRepository leconConduiteRepository;
    private final CandidatRepository candidatRepository;
    private final MoniteurRepository moniteurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final JournalService journalService;

    public LeconConduiteService(LeconConduiteRepository leconConduiteRepository,
            CandidatRepository candidatRepository,
            MoniteurRepository moniteurRepository,
            VehiculeRepository vehiculeRepository,
            JournalService journalService) {
        this.leconConduiteRepository = leconConduiteRepository;
        this.candidatRepository = candidatRepository;
        this.moniteurRepository = moniteurRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.journalService = journalService;
    }

    @Transactional(readOnly = true)
    public Page<LeconConduite> lister(String motCle, StatutLecon statut, Long candidatId,
            Long moniteurId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin,
            String tri, String direction, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        String champTri = "statut".equalsIgnoreCase(tri) ? "statut"
                : "candidat".equalsIgnoreCase(tri) ? "candidat.nom"
                : "moniteur".equalsIgnoreCase(tri) ? "moniteur.nom" : "dateHeureDebut";
        Sort.Direction sens = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        LocalDateTime debut = dateDebut == null ? null : dateDebut.atStartOfDay();
        LocalDateTime fin = dateFin == null ? null : dateFin.plusDays(1).atStartOfDay();
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille, Sort.by(sens, champTri));

        return leconConduiteRepository.listerAvecFiltres(terme, statut, candidatId,
                moniteurId, vehiculeId, debut, fin, pagination);
    }

    @Transactional(readOnly = true)
    public List<LeconConduite> listerPourMoniteurEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new RegleGestionException("L'adresse e-mail du moniteur est obligatoire");
        }
        return leconConduiteRepository.findByMoniteur_Utilisateur_EmailOrderByDateHeureDebutAsc(email);
    }

    @Transactional(readOnly = true)
    public List<LeconConduite> listerPourMoniteurId(Long moniteurId) {
        return leconConduiteRepository.findByMoniteur_IdOrderByDateHeureDebutAsc(moniteurId);
    }

    @Transactional(readOnly = true)
    public LeconConduite trouverParId(Long id) {
        return leconConduiteRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Leçon introuvable"));
    }

    public LeconConduite enregistrer(LeconConduite lecon) {
        if (lecon.getDateHeureDebut() == null) {
            throw new RegleGestionException("La date et l'heure de début sont obligatoires");
        }
        if (lecon.getDureeMinutes() <= 0) {
            throw new RegleGestionException("La durée de la leçon doit être strictement positive");
        }
        if (lecon.getStatut() == null) {
            throw new RegleGestionException("Le statut de la leçon est obligatoire");
        }

        boolean creation = lecon.getId() == null;
        LeconConduite existante = creation ? null : trouverParId(lecon.getId());
        if (existante != null && existante.getStatut() == StatutLecon.ANNULEE) {
            throw new RegleGestionException(
                    "Une leçon annulée ne peut pas être modifiée ni replanifiée");
        }

        Candidat candidat = trouverCandidat(lecon);
        Moniteur moniteur = trouverMoniteur(lecon);
        Vehicule vehicule = trouverVehicule(lecon);
        validerRessources(existante, moniteur, vehicule, lecon.getStatut());

        if (lecon.getStatut() == StatutLecon.PLANIFIEE) {
            verifierAbsenceChevauchement(lecon, existante);
        }

        LeconConduite leconEnregistree;
        if (creation) {
            lecon.setCandidat(candidat);
            lecon.setMoniteur(moniteur);
            lecon.setVehicule(vehicule);
            leconEnregistree = leconConduiteRepository.save(lecon);
        } else {
            existante.setDateHeureDebut(lecon.getDateHeureDebut());
            existante.setDureeMinutes(lecon.getDureeMinutes());
            existante.setStatut(lecon.getStatut());
            existante.setCandidat(candidat);
            existante.setMoniteur(moniteur);
            existante.setVehicule(vehicule);
            leconEnregistree = leconConduiteRepository.save(existante);
        }

        journalService.enregistrer((creation ? "Création" : "Modification")
                + " leçon de conduite id=" + leconEnregistree.getId());
        return leconEnregistree;
    }

    public LeconConduite changerStatut(Long id, StatutLecon statut) {
        if (statut == null) {
            throw new RegleGestionException("Le statut de la leçon est obligatoire");
        }

        LeconConduite lecon = trouverParId(id);
        if (lecon.getStatut() == StatutLecon.ANNULEE && statut != StatutLecon.ANNULEE) {
            throw new RegleGestionException(
                    "Une leçon annulée ne peut pas être replanifiée ni marquée comme effectuée");
        }
        if (lecon.getStatut() == statut) {
            return lecon;
        }
        if (statut == StatutLecon.PLANIFIEE) {
            validerRessources(lecon, lecon.getMoniteur(), lecon.getVehicule(), statut);
            verifierAbsenceChevauchement(lecon, lecon);
        }

        lecon.setStatut(statut);
        LeconConduite leconEnregistree = leconConduiteRepository.save(lecon);
        String action = statut == StatutLecon.ANNULEE
                ? "Annulation" : "Changement de statut";
        journalService.enregistrer(action + " leçon de conduite id=" + id
                + " statut=" + statut.name());
        return leconEnregistree;
    }

    public LeconConduite validerPourMoniteur(Long id, String emailMoniteur) {
        if (emailMoniteur == null || emailMoniteur.isBlank()) {
            throw new RegleGestionException("L'adresse e-mail du moniteur est obligatoire");
        }
        LeconConduite lecon = trouverParId(id);
        Moniteur moniteurAffecte = lecon.getMoniteur();
        if (moniteurAffecte.getUtilisateur() == null
                || !emailMoniteur.equalsIgnoreCase(moniteurAffecte.getUtilisateur().getEmail())) {
            throw new RegleGestionException("Vous ne pouvez valider que vos propres leçons");
        }
        if (lecon.getStatut() != StatutLecon.PLANIFIEE) {
            throw new RegleGestionException("Seule une leçon planifiée peut être validée");
        }
        return changerStatut(id, StatutLecon.EFFECTUEE);
    }

    public void supprimer(Long id) {
        LeconConduite lecon = trouverParId(id);
        leconConduiteRepository.delete(lecon);
        journalService.enregistrer("Suppression leçon de conduite id=" + id);
    }

    private Candidat trouverCandidat(LeconConduite lecon) {
        if (lecon.getCandidat() == null || lecon.getCandidat().getId() == null) {
            throw new RegleGestionException("Le candidat est obligatoire");
        }
        return candidatRepository.findById(lecon.getCandidat().getId())
                .orElseThrow(() -> new RegleGestionException("Le candidat sélectionné est introuvable"));
    }

    private Moniteur trouverMoniteur(LeconConduite lecon) {
        if (lecon.getMoniteur() == null || lecon.getMoniteur().getId() == null) {
            throw new RegleGestionException("Le moniteur est obligatoire");
        }
        return moniteurRepository.findById(lecon.getMoniteur().getId())
                .orElseThrow(() -> new RegleGestionException("Le moniteur sélectionné est introuvable"));
    }

    private Vehicule trouverVehicule(LeconConduite lecon) {
        if (lecon.getVehicule() == null || lecon.getVehicule().getId() == null) {
            throw new RegleGestionException("Le véhicule est obligatoire");
        }
        return vehiculeRepository.findById(lecon.getVehicule().getId())
                .orElseThrow(() -> new RegleGestionException("Le véhicule sélectionné est introuvable"));
    }

    private void validerRessources(LeconConduite existante,
            Moniteur moniteur, Vehicule vehicule, StatutLecon statut) {
        if (!moniteur.isActif()) {
            throw new RegleGestionException("Le moniteur sélectionné n'est pas actif");
        }

        if (statut == StatutLecon.PLANIFIEE
                && vehicule.getEtat() != EtatVehicule.DISPONIBLE) {
            throw new RegleGestionException(
                    "Le véhicule doit être disponible pour planifier la leçon");
        }
    }

    private void verifierAbsenceChevauchement(LeconConduite lecon, LeconConduite existante) {
        LocalDateTime debut = lecon.getDateHeureDebut();
        LocalDateTime fin = lecon.getDateHeureFin();

        verifierChevauchement(leconConduiteRepository.findByMoniteur_IdAndStatut(
                lecon.getMoniteur().getId(), StatutLecon.PLANIFIEE), lecon, existante, debut, fin,
                "Ce moniteur a déjà une leçon planifiée sur ce créneau");
        verifierChevauchement(leconConduiteRepository.findByVehicule_IdAndStatut(
                lecon.getVehicule().getId(), StatutLecon.PLANIFIEE), lecon, existante, debut, fin,
                "Ce véhicule est déjà affecté à une leçon planifiée sur ce créneau");
        verifierChevauchement(leconConduiteRepository.findByCandidat_IdAndStatut(
                lecon.getCandidat().getId(), StatutLecon.PLANIFIEE), lecon, existante, debut, fin,
                "Ce candidat a déjà une leçon planifiée sur ce créneau");
    }

    private void verifierChevauchement(List<LeconConduite> lecons, LeconConduite lecon,
            LeconConduite existante, LocalDateTime debut, LocalDateTime fin, String message) {
        for (LeconConduite autre : lecons) {
            if (existante != null && autre.getId().equals(existante.getId())) {
                continue;
            }
            if (autre.getDateHeureDebut().isBefore(fin) && debut.isBefore(autre.getDateHeureFin())) {
                throw new RegleGestionException(message);
            }
        }
    }
}
