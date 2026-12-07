package ga.inptic.autoecole.service;

import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ga.inptic.autoecole.entity.EtatVehicule;
import ga.inptic.autoecole.entity.Vehicule;
import ga.inptic.autoecole.exception.RegleGestionException;
import ga.inptic.autoecole.repository.LeconConduiteRepository;
import ga.inptic.autoecole.repository.VehiculeRepository;

/** Applique les règles métier des véhicules. */
@Service
@Transactional
public class VehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final LeconConduiteRepository leconConduiteRepository;
    private final JournalService journalService;

    public VehiculeService(VehiculeRepository vehiculeRepository,
            LeconConduiteRepository leconConduiteRepository,
            JournalService journalService) {
        this.vehiculeRepository = vehiculeRepository;
        this.leconConduiteRepository = leconConduiteRepository;
        this.journalService = journalService;
    }

    @Transactional(readOnly = true)
    public Page<Vehicule> lister(String motCle, String tri, String direction, int page, int taille) {
        String terme = motCle == null ? "" : motCle.trim();
        String champTri = "modele".equalsIgnoreCase(tri) ? "modele" : "immatriculation";
        Sort.Direction sens = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pagination = PageRequest.of(Math.max(page, 0), taille, Sort.by(sens, champTri));

        return vehiculeRepository
                .findByImmatriculationContainingIgnoreCaseOrModeleContainingIgnoreCase(
                        terme, terme, pagination);
    }

    @Transactional(readOnly = true)
    public Vehicule trouverParId(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new RegleGestionException("Véhicule introuvable"));
    }

    public Vehicule enregistrer(Vehicule vehicule) {
        if (vehicule.getImmatriculation() == null || vehicule.getImmatriculation().isBlank()) {
            throw new RegleGestionException("L'immatriculation est obligatoire");
        }

        String immatriculation = vehicule.getImmatriculation().trim().toUpperCase(Locale.ROOT);
        vehicule.setImmatriculation(immatriculation);

        if (vehicule.getId() == null) {
            if (vehiculeRepository.existsByImmatriculationIgnoreCase(immatriculation)) {
                throw new RegleGestionException("Cette immatriculation existe déjà");
            }
        } else {
            trouverParId(vehicule.getId());
            if (vehiculeRepository.existsByImmatriculationIgnoreCaseAndIdNot(
                    immatriculation, vehicule.getId())) {
                throw new RegleGestionException("Cette immatriculation existe déjà");
            }
        }

        boolean creation = vehicule.getId() == null;
        Vehicule vehiculeEnregistre = vehiculeRepository.save(vehicule);
        journalService.enregistrer((creation ? "Création" : "Modification")
                + " véhicule id=" + vehiculeEnregistre.getId()
                + " immatriculation=" + vehiculeEnregistre.getImmatriculation());
        return vehiculeEnregistre;
    }

    public Vehicule changerEtat(Long id, EtatVehicule etat) {
        if (etat == null) {
            throw new RegleGestionException("L'état du véhicule est obligatoire");
        }

        Vehicule vehicule = trouverParId(id);
        vehicule.setEtat(etat);
        Vehicule vehiculeEnregistre = vehiculeRepository.save(vehicule);
        journalService.enregistrer("Changement d'état du véhicule id="
                + id + " état=" + etat.name());
        return vehiculeEnregistre;
    }

    public void supprimer(Long id) {
        Vehicule vehicule = trouverParId(id);
        if (leconConduiteRepository.existsByVehicule(vehicule)) {
            throw new RegleGestionException(
                    "Impossible de supprimer ce véhicule : des leçons y sont rattachées");
        }

        vehiculeRepository.delete(vehicule);
        journalService.enregistrer("Suppression véhicule id="
                + id + " immatriculation=" + vehicule.getImmatriculation());
    }
}
