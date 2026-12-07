package ga.inptic.autoecole.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import ga.inptic.autoecole.entity.Utilisateur;
import ga.inptic.autoecole.repository.UtilisateurRepository;

/** Prépare les informations et les accès de la page d'accueil. */
@Controller
public class HomeController {

    private final UtilisateurRepository utilisateurRepository;

    public HomeController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/")
    public String afficherAccueil(Authentication authentication, Model model) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Le compte connecté est introuvable."));

        model.addAttribute("nomComplet", utilisateur.getNomComplet());
        model.addAttribute("estGerant", possedeAutorite(authentication, "ROLE_GERANT"));
        model.addAttribute("estSecretaire", possedeAutorite(authentication, "ROLE_SECRETAIRE"));
        model.addAttribute("estMoniteur", possedeAutorite(authentication, "ROLE_MONITEUR"));
        model.addAttribute("estCandidat", possedeAutorite(authentication, "ROLE_CANDIDAT"));

        return "index";
    }

    private boolean possedeAutorite(Authentication authentication, String autorite) {
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(autorite));
    }
}
