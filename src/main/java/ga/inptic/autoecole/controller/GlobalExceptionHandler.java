package ga.inptic.autoecole.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import ga.inptic.autoecole.exception.RegleGestionException;

/** Présente des messages adaptés pour les erreurs métier et techniques. */
@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RegleGestionException.class)
    public ModelAndView gererRegleGestion(RegleGestionException exception) {
        ModelAndView resultat = new ModelAndView("error/error");
        resultat.setStatus(HttpStatus.BAD_REQUEST);
        resultat.addObject("messageErreur", exception.getMessage());
        return resultat;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView gererErreurInattendue(Exception exception) {
        LOGGER.error("Une erreur inattendue est survenue pendant le traitement d'une requête.", exception);
        ModelAndView resultat = new ModelAndView("error/error");
        resultat.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        resultat.addObject("messageErreur",
                "Une erreur technique est survenue. Veuillez réessayer ultérieurement.");
        return resultat;
    }
}
