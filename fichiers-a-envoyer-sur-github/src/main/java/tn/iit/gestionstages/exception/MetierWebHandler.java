package tn.iit.gestionstages.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;

// Pages Thymeleaf : revient à la liste concernée avec le message d'erreur (bandeau rouge)
@ControllerAdvice(basePackages = "tn.iit.gestionstages.controller.web")
public class MetierWebHandler {

    @ExceptionHandler(MetierException.class)
    public String erreurMetier(MetierException ex, HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        // "/etudiants/3/supprimer" -> "/etudiants"
        String chemin = request.getRequestURI().substring(request.getContextPath().length());
        return "redirect:/" + chemin.split("/")[1];
    }
}
