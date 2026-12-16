package tn.iit.gestionstages.controller.web;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EnseignantDemo;
import tn.iit.gestionstages.controller.web.demo.StageDemo;

@Controller
@RequestMapping("/espace-enseignant")
public class EspaceEnseignantController {

    private final DonneesDemo donnees;

    public EspaceEnseignantController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    // 1) Page de choix : "Qui êtes-vous ?" (simulation de la connexion)
    @GetMapping
    public String choisirEnseignant(Model model) {
        model.addAttribute("enseignants", donnees.getEnseignants());
        return "espace-enseignant/choix";
    }

    // 2) Tableau de bord de l'enseignant : SES stages et SES étudiants
    @GetMapping("/{enseignantId}")
    public String tableauDeBord(@PathVariable Long enseignantId, Model model,
                                RedirectAttributes redirectAttributes) {

        Optional<EnseignantDemo> enseignant = donnees.trouverEnseignant(enseignantId);
        if (enseignant.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Enseignant introuvable.");
            return "redirect:/espace-enseignant";
        }

        // On garde seulement les stages encadrés par CET enseignant
        List<StageDemo> mesStages = donnees.getStages().stream()
                .filter(s -> enseignantId.equals(s.getEnseignantId()))
                .toList();
        mesStages.forEach(donnees::completerNoms);

        long enCours  = mesStages.stream().filter(s -> "EN_COURS".equals(s.getStatut())).count();
        long termines = mesStages.stream().filter(s -> "TERMINE".equals(s.getStatut())).count();

        model.addAttribute("enseignant", enseignant.get());
        model.addAttribute("mesStages", mesStages);
        model.addAttribute("nbEtudiants", mesStages.size());
        model.addAttribute("enCours", enCours);
        model.addAttribute("termines", termines);
        return "espace-enseignant/tableau-de-bord";
    }
}