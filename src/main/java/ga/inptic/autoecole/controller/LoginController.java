package ga.inptic.autoecole.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Affiche le formulaire de connexion. */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String afficherFormulaireConnexion() {
        return "login";
    }
}
