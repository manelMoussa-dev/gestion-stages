package tn.iit.gestionstages.controller.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

@Controller
public class StatistiqueWebController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;

    public StatistiqueWebController(StageService stageService, EtudiantService etudiantService,
                                    EnseignantService enseignantService, EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {

        List<Stage> stages = stageService.lister();
        List<Entreprise> entreprises = entrepriseService.lister();

        // 1) Les 4 chiffres principaux
        model.addAttribute("nbEtudiants", etudiantService.lister().size());
        model.addAttribute("nbEnseignants", enseignantService.lister().size());
        model.addAttribute("nbEntreprises", entreprises.size());
        model.addAttribute("nbStages", stages.size());

        // 2) Stages par statut
        long enAttente = stages.stream().filter(s -> s.getStatut() == StatutStage.EN_ATTENTE).count();
        long enCours   = stages.stream().filter(s -> s.getStatut() == StatutStage.EN_COURS).count();
        long termines  = stages.stream().filter(s -> s.getStatut() == StatutStage.TERMINE).count();
        model.addAttribute("enAttente", enAttente);
        model.addAttribute("enCours", enCours);
        model.addAttribute("termines", termines);

        // 3) Taux d'encadrement (stages qui ont un enseignant)
        long avecEncadrant = stages.stream().filter(s -> s.getEnseignant() != null).count();
        long tauxEncadrement = stages.isEmpty() ? 0 : Math.round(avecEncadrant * 100.0 / stages.size());
        model.addAttribute("avecEncadrant", avecEncadrant);
        model.addAttribute("nonAffectes", stages.size() - avecEncadrant);
        model.addAttribute("tauxEncadrement", tauxEncadrement);

        // 4) Nombre de stages par entreprise (pour le graphique en barres)
        List<String> nomsEntreprises = new ArrayList<>();
        List<Long> stagesParEntreprise = new ArrayList<>();
        for (Entreprise e : entreprises) {
            long nb = stages.stream().filter(s -> e.getId().equals(s.getEntreprise().getId())).count();
            nomsEntreprises.add(e.getNom());
            stagesParEntreprise.add(nb);
        }
        model.addAttribute("nomsEntreprises", nomsEntreprises);
        model.addAttribute("stagesParEntreprise", stagesParEntreprise);

        return "statistiques";
    }
}