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
import tn.iit.gestionstages.controller.web.demo.StageDemo;

@Controller
@RequestMapping("/stages")
public class StageWebController {

    private final DonneesDemo donnees;
    private final List<StageDemo> stages;
    private long prochainId = 3;

    public StageWebController(DonneesDemo donnees) {
        this.donnees = donnees;
        this.stages = donnees.getStages();
    }

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // Envoie AUTOMATIQUEMENT les 3 listes à toutes les pages de ce contrôleur
    // (pour remplir les listes déroulantes du formulaire)
    @ModelAttribute
    public void ajouterListes(Model model) {
        model.addAttribute("listeEtudiants", donnees.getEtudiants());
        model.addAttribute("listeEntreprises", donnees.getEntreprises());
        model.addAttribute("listeEnseignants", donnees.getEnseignants());
    }

    // Remplit les noms à afficher à partir des id
    private void completerNoms(StageDemo s) {
        s.setEtudiantNom(donnees.getEtudiants().stream()
                .filter(e -> e.getId().equals(s.getEtudiantId()))
                .map(e -> e.getPrenom() + " " + e.getNom())
                .findFirst().orElse("—"));

        s.setEntrepriseNom(donnees.getEntreprises().stream()
                .filter(e -> e.getId().equals(s.getEntrepriseId()))
                .map(e -> e.getNom())
                .findFirst().orElse("—"));

        s.setEnseignantNom(donnees.getEnseignants().stream()
                .filter(e -> e.getId().equals(s.getEnseignantId()))
                .map(e -> e.getPrenom() + " " + e.getNom())
                .findFirst().orElse(null));
    }

    // Chercher un stage par son id
    private Optional<StageDemo> trouver(Long id) {
        return stages.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        stages.forEach(this::completerNoms);
        model.addAttribute("stages", stages);
        return "stages/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        StageDemo stage = new StageDemo();
        stage.setStatut("EN_ATTENTE");   // statut par défaut
        model.addAttribute("stage", stage);
        return "stages/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<StageDemo> stage = trouver(id);
        if (stage.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Stage introuvable.");
            return "redirect:/stages";
        }
        model.addAttribute("stage", stage.get());
        return "stages/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("stage") StageDemo stage,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        // Règle spéciale : la date de fin doit être APRÈS la date de début
        if (stage.getDateDebut() != null && stage.getDateFin() != null
                && !stage.getDateFin().isAfter(stage.getDateDebut())) {
            resultat.rejectValue("dateFin", "dates.invalides",
                    "La date de fin doit être après la date de début");
        }

        if (resultat.hasErrors()) {
            return "stages/formulaire";
        }

        if (stage.getId() == null) {
            stage.setId(prochainId++);
            stages.add(stage);
            redirectAttributes.addFlashAttribute("message", "Stage ajouté avec succès !");
        } else {
            for (int i = 0; i < stages.size(); i++) {
                if (stages.get(i).getId().equals(stage.getId())) {
                    stages.set(i, stage);
                }
            }
            redirectAttributes.addFlashAttribute("message", "Stage modifié avec succès !");
        }
        return "redirect:/stages";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean supprime = stages.removeIf(s -> s.getId().equals(id));
        if (supprime) {
            redirectAttributes.addFlashAttribute("message", "Stage supprimé avec succès !");
        } else {
            redirectAttributes.addFlashAttribute("erreur", "Stage introuvable.");
        }
        return "redirect:/stages";
    }
}