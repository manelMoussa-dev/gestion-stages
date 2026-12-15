package tn.iit.gestionstages.controller.web;

import java.util.ArrayList;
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
import tn.iit.gestionstages.controller.web.demo.EnseignantDemo;

@Controller
@RequestMapping("/enseignants")
public class EnseignantWebController {

    // ⚠️ Données d'exemple TEMPORAIRES (en attendant le service du membre 3)
    private final List<EnseignantDemo> enseignants = new ArrayList<>(List.of(
        new EnseignantDemo(1L, "Ben Salem", "Karim", "karim.bensalem@iit.tn", "Intelligence Artificielle"),
        new EnseignantDemo(2L, "Jaziri", "Leila", "leila.jaziri@iit.tn", "Génie Logiciel"),
        new EnseignantDemo(3L, "Hammami", "Nabil", "nabil.hammami@iit.tn", "Big Data")
    ));
    private long prochainId = 4;

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // Chercher un enseignant par son id
    private Optional<EnseignantDemo> trouver(Long id) {
        return enseignants.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("enseignants", enseignants);
        return "enseignants/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("enseignant", new EnseignantDemo());
        return "enseignants/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<EnseignantDemo> enseignant = trouver(id);
        if (enseignant.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Enseignant introuvable.");
            return "redirect:/enseignants";
        }
        model.addAttribute("enseignant", enseignant.get());
        return "enseignants/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("enseignant") EnseignantDemo enseignant,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        if (resultat.hasErrors()) {
            return "enseignants/formulaire";
        }

        if (enseignant.getId() == null) {
            enseignant.setId(prochainId++);
            enseignants.add(enseignant);
            redirectAttributes.addFlashAttribute("message", "Enseignant ajouté avec succès !");
        } else {
            for (int i = 0; i < enseignants.size(); i++) {
                if (enseignants.get(i).getId().equals(enseignant.getId())) {
                    enseignants.set(i, enseignant);
                }
            }
            redirectAttributes.addFlashAttribute("message", "Enseignant modifié avec succès !");
        }
        return "redirect:/enseignants";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean supprime = enseignants.removeIf(e -> e.getId().equals(id));
        if (supprime) {
            redirectAttributes.addFlashAttribute("message", "Enseignant supprimé avec succès !");
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Enseignant introuvable.");
        }
        return "redirect:/enseignants";
    }
}