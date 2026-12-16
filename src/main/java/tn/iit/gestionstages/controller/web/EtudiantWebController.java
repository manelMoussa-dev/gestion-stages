package tn.iit.gestionstages.controller.web;

import java.util.List;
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
import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EtudiantDemo;

@Controller
@RequestMapping("/etudiants")
public class EtudiantWebController {

    // La liste vient maintenant de l'armoire commune DonneesDemo
    private final List<EtudiantDemo> etudiants;
    private long prochainId = 4;

    // Spring "injecte" automatiquement DonneesDemo ici
    public EtudiantWebController(DonneesDemo donneesDemo) {
        this.etudiants = donneesDemo.getEtudiants();
    }

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // Chercher un étudiant par son id
    private Optional<EtudiantDemo> trouver(Long id) {
        return etudiants.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiants);
        return "etudiants/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("etudiant", new EtudiantDemo());
        return "etudiants/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<EtudiantDemo> etudiant = trouver(id);
        if (etudiant.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Étudiant introuvable.");
            return "redirect:/etudiants";
        }
        model.addAttribute("etudiant", etudiant.get());
        return "etudiants/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("etudiant") EtudiantDemo etudiant,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        if (resultat.hasErrors()) {
            return "etudiants/formulaire";
        }

        if (etudiant.getId() == null) {
            etudiant.setId(prochainId++);
            etudiants.add(etudiant);
            redirectAttributes.addFlashAttribute("message", "Étudiant ajouté avec succès !");
        } else {
            for (int i = 0; i < etudiants.size(); i++) {
                if (etudiants.get(i).getId().equals(etudiant.getId())) {
                    etudiants.set(i, etudiant);
                }
            }
            redirectAttributes.addFlashAttribute("message", "Étudiant modifié avec succès !");
        }
        return "redirect:/etudiants";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean supprime = etudiants.removeIf(e -> e.getId().equals(id));
        if (supprime) {
            redirectAttributes.addFlashAttribute("message", "Étudiant supprimé avec succès !");
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Étudiant introuvable.");
        }
        return "redirect:/etudiants";
    }
}