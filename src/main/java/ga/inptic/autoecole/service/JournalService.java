package ga.inptic.autoecole.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Centralise la journalisation des actions avec l'identité de leur auteur. */
@Service
public class JournalService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JournalService.class);

    public void enregistrer(String action) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = "système";

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            email = authentication.getName();
        }

        LOGGER.info("[{}] {}", email, action);
    }
}
