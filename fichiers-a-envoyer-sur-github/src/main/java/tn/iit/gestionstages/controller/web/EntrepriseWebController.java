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
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.service.EntrepriseService;

@Controller
@RequestMapping("/entreprises")
public class EntrepriseWebController {

    private final EntrepriseService entrepriseService;

    public EntrepriseWebController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("entreprises", entrepriseService.lister());
        return "entreprises/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        return "entreprises/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<Entreprise> entreprise = entrepriseService.trouver(id);
        if (entreprise.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Entreprise introuvable.");
            return "redirect:/entreprises";
        }
        model.addAttribute("entreprise", entreprise.get());
        return "entreprises/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("entreprise") Entreprise entreprise,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        if (resultat.hasErrors()) {
            return "entreprises/formulaire";
        }

        if (entreprise.getId() == null) {
            entrepriseService.creer(entreprise);
            redirectAttributes.addFlashAttribute("message", "Entreprise ajoutée avec succès !");
        } else {
            entrepriseService.modifier(entreprise.getId(), entreprise);
            redirectAttributes.addFlashAttribute("message", "Entreprise modifiée avec succès !");
        }
        return "redirect:/entreprises";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        entrepriseService.supprimer(id);
        redirectAttributes.addFlashAttribute("message", "Entreprise supprimée avec succès !");
        return "redirect:/entreprises";
    }
}