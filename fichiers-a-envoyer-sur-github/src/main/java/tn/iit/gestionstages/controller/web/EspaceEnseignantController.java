package tn.iit.gestionstages.controller.web;

import java.util.Comparator;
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
import tn.iit.gestionstages.controller.web.form.StageForm;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.EtapeAvancement;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.service.SuiviService;

@Controller
@RequestMapping("/espace-enseignant")
public class EspaceEnseignantController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final SuiviService suiviService;

    public EspaceEnseignantController(EnseignantService enseignantService, StageService stageService,
                                      SuiviService suiviService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.suiviService = suiviService;
    }

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // ================= 1) CHOIX DU PROFIL =================
    @GetMapping
    public String choisirEnseignant(Model model) {
        model.addAttribute("enseignants", enseignantService.lister());
        return "espace-enseignant/choix";
    }

    // ================= 2) TABLEAU DE BORD =================
    @GetMapping("/{enseignantId}")
    public String tableauDeBord(@PathVariable Long enseignantId, Model model,
                                RedirectAttributes redirectAttributes) {

        Optional<Enseignant> enseignant = enseignantService.trouver(enseignantId);
        if (enseignant.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Enseignant introuvable.");
            return "redirect:/espace-enseignant";
        }

        List<StageForm> mesStages = stageService.listerParEnseignant(enseignantId).stream()
                .map(StageForm::new)
                .toList();

        long enCours  = mesStages.stream().filter(s -> "EN_COURS".equals(s.getStatut())).count();
        long termines = mesStages.stream().filter(s -> "TERMINE".equals(s.getStatut())).count();

        model.addAttribute("enseignant", enseignant.get());
        model.addAttribute("mesStages", mesStages);
        model.addAttribute("nbEtudiants", mesStages.size());
        model.addAttribute("enCours", enCours);
        model.addAttribute("termines", termines);
        return "espace-enseignant/tableau-de-bord";
    }

    // ================= 3) PAGE DE SUIVI D'UN STAGE =================

    // 🔒 Le stage doit exister ET être encadré par CET enseignant
    private Optional<StageForm> stageDeLEnseignant(Long enseignantId, Long stageId) {
        return stageService.trouverPourEnseignant(stageId, enseignantId).map(StageForm::new);
    }

    // Prépare toutes les données de la page de suivi
    private void remplirPageSuivi(Model model, Enseignant enseignant, StageForm stage) {
        List<Reunion> reunions = suiviService.listerReunions(stage.getId()).stream()
                .sorted(Comparator.comparing(Reunion::getDate).reversed())
                .toList();

        List<Observation> observations = suiviService.listerObservations(stage.getId()).stream()
                .sorted(Comparator.comparing(Observation::getDate).reversed())
                .toList();

        List<EtapeAvancement> etapes = suiviService.listerEtapes(stage.getId());

        long nbValidees = etapes.stream().filter(EtapeAvancement::isValidee).count();
        long progression = etapes.isEmpty() ? 0 : Math.round(nbValidees * 100.0 / etapes.size());

        model.addAttribute("enseignant", enseignant);
        model.addAttribute("stage", stage);
        model.addAttribute("reunions", reunions);
        model.addAttribute("observations", observations);
        model.addAttribute("etapes", etapes);
        model.addAttribute("nbValidees", nbValidees);
        model.addAttribute("progression", progression);

        // Formulaires vides (sauf s'ils contiennent déjà des erreurs à réafficher)
        if (!model.containsAttribute("nouvelleReunion")) {
            model.addAttribute("nouvelleReunion", new Reunion());
        }
        if (!model.containsAttribute("nouvelleObservation")) {
            model.addAttribute("nouvelleObservation", new Observation());
        }
    }

    // Afficher la page de suivi
    @GetMapping("/{enseignantId}/stages/{stageId}")
    public String suivi(@PathVariable Long enseignantId, @PathVariable Long stageId,
                        Model model, RedirectAttributes redirectAttributes) {

        Optional<Enseignant> enseignant = enseignantService.trouver(enseignantId);
        Optional<StageForm> stage = stageDeLEnseignant(enseignantId, stageId);
        if (enseignant.isEmpty() || stage.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Stage introuvable ou non affecté à cet enseignant.");
            return "redirect:/espace-enseignant";
        }

        remplirPageSuivi(model, enseignant.get(), stage.get());
        return "espace-enseignant/suivi";
    }

    // 📅 Afficher la page de suivi avec le formulaire de réunion REMPLI (modification)
    @GetMapping("/{enseignantId}/stages/{stageId}/reunions/{reunionId}/modifier")
    public String formulaireReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                    @PathVariable Long reunionId,
                                    Model model, RedirectAttributes redirectAttributes) {

        if (stageDeLEnseignant(enseignantId, stageId).isPresent()) {
            model.addAttribute("nouvelleReunion", suiviService.obtenirReunion(stageId, reunionId));
        }
        return suivi(enseignantId, stageId, model, redirectAttributes);
    }

    // 📅 Enregistrer une réunion : AJOUT (pas d'id) ou MODIFICATION (avec id)
    @PostMapping("/{enseignantId}/stages/{stageId}/reunions")
    public String enregistrerReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                     @Valid @ModelAttribute("nouvelleReunion") Reunion reunion,
                                     BindingResult resultat,
                                     Model model, RedirectAttributes redirectAttributes) {

        Optional<Enseignant> enseignant = enseignantService.trouver(enseignantId);
        Optional<StageForm> stage = stageDeLEnseignant(enseignantId, stageId);
        if (enseignant.isEmpty() || stage.isEmpty()) {
            return "redirect:/espace-enseignant";
        }

        if (resultat.hasErrors()) {
            remplirPageSuivi(model, enseignant.get(), stage.get());
            return "espace-enseignant/suivi";
        }

        if (reunion.getId() == null) {
            suiviService.ajouterReunion(stageId, reunion);
            redirectAttributes.addFlashAttribute("message", "Réunion ajoutée avec succès !");
        } else {
            suiviService.modifierReunion(stageId, reunion.getId(), reunion);
            redirectAttributes.addFlashAttribute("message", "Réunion modifiée avec succès !");
        }
        return "redirect:/espace-enseignant/" + enseignantId + "/stages/" + stageId + "#reunions";
    }

    // 📅 Supprimer une réunion
    @PostMapping("/{enseignantId}/stages/{stageId}/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                   @PathVariable Long reunionId, RedirectAttributes redirectAttributes) {

        if (stageDeLEnseignant(enseignantId, stageId).isEmpty()) {
            return "redirect:/espace-enseignant";
        }

        suiviService.supprimerReunion(stageId, reunionId);
        redirectAttributes.addFlashAttribute("message", "Réunion supprimée avec succès !");
        return "redirect:/espace-enseignant/" + enseignantId + "/stages/" + stageId + "#reunions";
    }

    // 💬 Ajouter une observation
    @PostMapping("/{enseignantId}/stages/{stageId}/observations")
    public String ajouterObservation(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                     @Valid @ModelAttribute("nouvelleObservation") Observation observation,
                                     BindingResult resultat,
                                     Model model, RedirectAttributes redirectAttributes) {

        Optional<Enseignant> enseignant = enseignantService.trouver(enseignantId);
        Optional<StageForm> stage = stageDeLEnseignant(enseignantId, stageId);
        if (enseignant.isEmpty() || stage.isEmpty()) {
            return "redirect:/espace-enseignant";
        }

        if (resultat.hasErrors()) {
            remplirPageSuivi(model, enseignant.get(), stage.get());
            return "espace-enseignant/suivi";
        }

        suiviService.ajouterObservation(stageId, observation);

        redirectAttributes.addFlashAttribute("message", "Observation ajoutée avec succès !");
        return "redirect:/espace-enseignant/" + enseignantId + "/stages/" + stageId + "#observations";
    }

    // ✅ Valider (ou annuler la validation d') une étape
    @PostMapping("/{enseignantId}/stages/{stageId}/etapes/{etapeId}/valider")
    public String validerEtape(@PathVariable Long enseignantId, @PathVariable Long stageId,
                               @PathVariable Long etapeId, RedirectAttributes redirectAttributes) {

        if (stageDeLEnseignant(enseignantId, stageId).isEmpty()) {
            return "redirect:/espace-enseignant";
        }

        EtapeAvancement etape = suiviService.basculerValidation(stageId, etapeId);
        redirectAttributes.addFlashAttribute("message",
                etape.isValidee() ? "Étape validée !" : "Validation annulée.");

        return "redirect:/espace-enseignant/" + enseignantId + "/stages/" + stageId + "#etapes";
    }
}