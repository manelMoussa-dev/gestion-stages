package tn.iit.gestionstages.controller.web;

import java.util.Optional;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.service.EnseignantService;

@Controller
@RequestMapping("/enseignants")
public class EnseignantWebController {

    private final EnseignantService enseignantService;

    public EnseignantWebController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("enseignants", enseignantService.lister());
        return "enseignants/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        return "enseignants/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<Enseignant> enseignant = enseignantService.trouver(id);
        if (enseignant.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Enseignant introuvable.");
            return "redirect:/enseignants";
        }
        model.addAttribute("enseignant", enseignant.get());
        return "enseignants/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("enseignant") Enseignant enseignant,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        if (resultat.hasErrors()) {
            return "enseignants/formulaire";
        }

        if (enseignant.getId() == null) {
            enseignantService.creer(enseignant);
            redirectAttributes.addFlashAttribute("message", "Enseignant ajouté avec succès !");
        } else {
            enseignantService.modifier(enseignant.getId(), enseignant);
            redirectAttributes.addFlashAttribute("message", "Enseignant modifié avec succès !");
        }
        return "redirect:/enseignants";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        enseignantService.supprimer(id);
        redirectAttributes.addFlashAttribute("message", "Enseignant supprimé avec succès !");
        return "redirect:/enseignants";
    }
}