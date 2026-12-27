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
import tn.iit.gestionstages.controller.web.form.StageForm;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/stages")
public class StageWebController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;
    private final EnseignantService enseignantService;

    public StageWebController(StageService stageService, EtudiantService etudiantService,
                              EntrepriseService entrepriseService, EnseignantService enseignantService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
        this.enseignantService = enseignantService;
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
        model.addAttribute("listeEtudiants", etudiantService.lister());
        model.addAttribute("listeEntreprises", entrepriseService.lister());
        model.addAttribute("listeEnseignants", enseignantService.lister());
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("stages", stageService.lister().stream().map(StageForm::new).toList());
        return "stages/liste";
    }

    // 2) Afficher le formulaire VIDE (ajout)
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        StageForm stage = new StageForm();
        stage.setStatut("EN_ATTENTE");   // statut par défaut
        model.addAttribute("stage", stage);
        return "stages/formulaire";
    }

    // 3) Afficher le formulaire REMPLI (modification)
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Optional<Stage> stage = stageService.trouver(id);
        if (stage.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Stage introuvable.");
            return "redirect:/stages";
        }
        model.addAttribute("stage", new StageForm(stage.get()));
        return "stages/formulaire";
    }

    // 4) Enregistrer : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("stage") StageForm stage,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        // Règle spéciale : la date de fin doit être APRÈS la date de début
        if (stage.getDateDebut() != null && stage.getDateFin() != null
                && !stageService.datesValides(stage.getDateDebut(), stage.getDateFin())) {
            resultat.rejectValue("dateFin", "dates.invalides", StageService.DATES_INVALIDES);
        }

        if (resultat.hasErrors()) {
            return "stages/formulaire";
        }

        if (stage.getId() == null) {
            stageService.creer(stage.versStage(),
                    stage.getEtudiantId(), stage.getEntrepriseId(), stage.getEnseignantId());
            redirectAttributes.addFlashAttribute("message", "Stage ajouté avec succès !");
        } else {
            stageService.modifier(stage.getId(), stage.versStage(),
                    stage.getEtudiantId(), stage.getEntrepriseId(), stage.getEnseignantId());
            redirectAttributes.addFlashAttribute("message", "Stage modifié avec succès !");
        }
        return "redirect:/stages";
    }

    // 5) Supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        stageService.supprimer(id);
        redirectAttributes.addFlashAttribute("message", "Stage supprimé avec succès !");
        return "redirect:/stages";
    }
}