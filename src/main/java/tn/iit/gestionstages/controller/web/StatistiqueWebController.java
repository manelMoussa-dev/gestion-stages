package tn.iit.gestionstages.controller.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EntrepriseDemo;
import tn.iit.gestionstages.controller.web.demo.StageDemo;

@Controller
public class StatistiqueWebController {

    private final DonneesDemo donnees;

    public StatistiqueWebController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {

        List<StageDemo> stages = donnees.getStages();

        // 1) Les 4 chiffres principaux
        model.addAttribute("nbEtudiants", donnees.getEtudiants().size());
        model.addAttribute("nbEnseignants", donnees.getEnseignants().size());
        model.addAttribute("nbEntreprises", donnees.getEntreprises().size());
        model.addAttribute("nbStages", stages.size());

        // 2) Stages par statut
        long enAttente = stages.stream().filter(s -> "EN_ATTENTE".equals(s.getStatut())).count();
        long enCours   = stages.stream().filter(s -> "EN_COURS".equals(s.getStatut())).count();
        long termines  = stages.stream().filter(s -> "TERMINE".equals(s.getStatut())).count();
        model.addAttribute("enAttente", enAttente);
        model.addAttribute("enCours", enCours);
        model.addAttribute("termines", termines);

        // 3) Taux d'encadrement (stages qui ont un enseignant)
        long avecEncadrant = stages.stream().filter(s -> s.getEnseignantId() != null).count();
        long tauxEncadrement = stages.isEmpty() ? 0 : Math.round(avecEncadrant * 100.0 / stages.size());
        model.addAttribute("avecEncadrant", avecEncadrant);
        model.addAttribute("nonAffectes", stages.size() - avecEncadrant);
        model.addAttribute("tauxEncadrement", tauxEncadrement);

        // 4) Nombre de stages par entreprise (pour le graphique en barres)
        List<String> nomsEntreprises = new ArrayList<>();
        List<Long> stagesParEntreprise = new ArrayList<>();
        for (EntrepriseDemo e : donnees.getEntreprises()) {
            long nb = stages.stream().filter(s -> e.getId().equals(s.getEntrepriseId())).count();
            nomsEntreprises.add(e.getNom());
            stagesParEntreprise.add(nb);
        }
        model.addAttribute("nomsEntreprises", nomsEntreprises);
        model.addAttribute("stagesParEntreprise", stagesParEntreprise);

        return "statistiques";
    }
}