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
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.service.EtudiantService;

@Controller
@RequestMapping("/etudiants")
public class EtudiantWebController {

    private final EtudiantService etudiantService;

    public EtudiantWebController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiantService.lister());
        return "etudiants/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        return "etudiants/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<Etudiant> etudiant = etudiantService.trouver(id);
        if (etudiant.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Étudiant introuvable.");
            return "redirect:/etudiants";
        }
        model.addAttribute("etudiant", etudiant.get());
        return "etudiants/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("etudiant") Etudiant etudiant,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        if (resultat.hasErrors()) {
            return "etudiants/formulaire";
        }

        if (etudiant.getId() == null) {
            etudiantService.creer(etudiant);
            redirectAttributes.addFlashAttribute("message", "Étudiant ajouté avec succès !");
        } else {
            etudiantService.modifier(etudiant.getId(), etudiant);
            redirectAttributes.addFlashAttribute("message", "Étudiant modifié avec succès !");
        }
        return "redirect:/etudiants";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        etudiantService.supprimer(id);
        redirectAttributes.addFlashAttribute("message", "Étudiant supprimé avec succès !");
        return "redirect:/etudiants";
    }
}