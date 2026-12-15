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
import tn.iit.gestionstages.controller.web.demo.EntrepriseDemo;

@Controller
@RequestMapping("/entreprises")
public class EntrepriseWebController {

    // ⚠️ Données d'exemple TEMPORAIRES (en attendant le service du membre 3)
    private final List<EntrepriseDemo> entreprises = new ArrayList<>(List.of(
        new EntrepriseDemo(1L, "TechNova", "Route de Tunis km 5, Sfax", "Développement logiciel", "contact@technova.tn"),
        new EntrepriseDemo(2L, "DataSphere", "Centre Urbain Nord, Tunis", "Data et Intelligence Artificielle", "rh@datasphere.tn"),
        new EntrepriseDemo(3L, "NetSecure", "Avenue Habib Bourguiba, Sousse", "Réseaux et Cybersécurité", "stage@netsecure.tn")
    ));
    private long prochainId = 4;

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // Chercher une entreprise par son id
    private Optional<EntrepriseDemo> trouver(Long id) {
        return entreprises.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("entreprises", entreprises);
        return "entreprises/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("entreprise", new EntrepriseDemo());
        return "entreprises/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<EntrepriseDemo> entreprise = trouver(id);
        if (entreprise.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Entreprise introuvable.");
            return "redirect:/entreprises";
        }
        model.addAttribute("entreprise", entreprise.get());
        return "entreprises/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("entreprise") EntrepriseDemo entreprise,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        if (resultat.hasErrors()) {
            return "entreprises/formulaire";
        }

        if (entreprise.getId() == null) {
            entreprise.setId(prochainId++);
            entreprises.add(entreprise);
            redirectAttributes.addFlashAttribute("message", "Entreprise ajoutée avec succès !");
        } else {
            for (int i = 0; i < entreprises.size(); i++) {
                if (entreprises.get(i).getId().equals(entreprise.getId())) {
                    entreprises.set(i, entreprise);
                }
            }
            redirectAttributes.addFlashAttribute("message", "Entreprise modifiée avec succès !");
        }
        return "redirect:/entreprises";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean supprime = entreprises.removeIf(e -> e.getId().equals(id));
        if (supprime) {
            redirectAttributes.addFlashAttribute("message", "Entreprise supprimée avec succès !");
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Entreprise introuvable.");
        }
        return "redirect:/entreprises";
    }
}