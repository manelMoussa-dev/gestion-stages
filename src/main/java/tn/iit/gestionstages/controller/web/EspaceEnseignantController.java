package tn.iit.gestionstages.controller.web;

import java.time.LocalDate;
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
import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EnseignantDemo;
import tn.iit.gestionstages.controller.web.demo.EtapeDemo;
import tn.iit.gestionstages.controller.web.demo.ObservationDemo;
import tn.iit.gestionstages.controller.web.demo.ReunionDemo;
import tn.iit.gestionstages.controller.web.demo.StageDemo;

@Controller
@RequestMapping("/espace-enseignant")
public class EspaceEnseignantController {

    private final DonneesDemo donnees;
    private long prochainIdReunion = 100;
    private long prochainIdObservation = 100;

    public EspaceEnseignantController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // ================= 1) CHOIX DU PROFIL =================
    @GetMapping
    public String choisirEnseignant(Model model) {
        model.addAttribute("enseignants", donnees.getEnseignants());
        return "espace-enseignant/choix";
    }

    // ================= 2) TABLEAU DE BORD =================
    @GetMapping("/{enseignantId}")
    public String tableauDeBord(@PathVariable Long enseignantId, Model model,
                                RedirectAttributes redirectAttributes) {

        Optional<EnseignantDemo> enseignant = donnees.trouverEnseignant(enseignantId);
        if (enseignant.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Enseignant introuvable.");
            return "redirect:/espace-enseignant";
        }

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

    // ================= 3) PAGE DE SUIVI D'UN STAGE =================

    // 🔒 Le stage doit exister ET être encadré par CET enseignant
    private Optional<StageDemo> stageDeLEnseignant(Long enseignantId, Long stageId) {
        return donnees.getStages().stream()
                .filter(s -> s.getId().equals(stageId) && enseignantId.equals(s.getEnseignantId()))
                .findFirst();
    }

    // Prépare toutes les données de la page de suivi
    private void remplirPageSuivi(Model model, EnseignantDemo enseignant, StageDemo stage) {
        donnees.completerNoms(stage);

        List<ReunionDemo> reunions = donnees.getReunions().stream()
                .filter(r -> r.getStageId().equals(stage.getId()))
                .sorted(Comparator.comparing(ReunionDemo::getDate).reversed())
                .toList();

        List<ObservationDemo> observations = donnees.getObservations().stream()
                .filter(o -> o.getStageId().equals(stage.getId()))
                .sorted(Comparator.comparing(ObservationDemo::getDate).reversed())
                .toList();

        List<EtapeDemo> etapes = donnees.getEtapes().stream()
                .filter(e -> e.getStageId().equals(stage.getId()))
                .toList();

        long nbValidees = etapes.stream().filter(EtapeDemo::isValidee).count();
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
            model.addAttribute("nouvelleReunion", new ReunionDemo());
        }
        if (!model.containsAttribute("nouvelleObservation")) {
            model.addAttribute("nouvelleObservation", new ObservationDemo());
        }
    }

    // Afficher la page de suivi
    @GetMapping("/{enseignantId}/stages/{stageId}")
    public String suivi(@PathVariable Long enseignantId, @PathVariable Long stageId,
                        Model model, RedirectAttributes redirectAttributes) {

        Optional<EnseignantDemo> enseignant = donnees.trouverEnseignant(enseignantId);
        Optional<StageDemo> stage = stageDeLEnseignant(enseignantId, stageId);
        if (enseignant.isEmpty() || stage.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Stage introuvable ou non affecté à cet enseignant.");
            return "redirect:/espace-enseignant";
        }

        remplirPageSuivi(model, enseignant.get(), stage.get());
        return "espace-enseignant/suivi";
    }

    // 📅 Ajouter une réunion
    @PostMapping("/{enseignantId}/stages/{stageId}/reunions")
    public String ajouterReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                 @Valid @ModelAttribute("nouvelleReunion") ReunionDemo reunion,
                                 BindingResult resultat,
                                 Model model, RedirectAttributes redirectAttributes) {

        Optional<EnseignantDemo> enseignant = donnees.trouverEnseignant(enseignantId);
        Optional<StageDemo> stage = stageDeLEnseignant(enseignantId, stageId);
        if (enseignant.isEmpty() || stage.isEmpty()) {
            return "redirect:/espace-enseignant";
        }

        if (resultat.hasErrors()) {
            remplirPageSuivi(model, enseignant.get(), stage.get());
            return "espace-enseignant/suivi";
        }

        reunion.setId(prochainIdReunion++);
        reunion.setStageId(stageId);
        donnees.getReunions().add(reunion);

        redirectAttributes.addFlashAttribute("message", "Réunion ajoutée avec succès !");
        return "redirect:/espace-enseignant/" + enseignantId + "/stages/" + stageId + "#reunions";
    }

    // 💬 Ajouter une observation
    @PostMapping("/{enseignantId}/stages/{stageId}/observations")
    public String ajouterObservation(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                     @Valid @ModelAttribute("nouvelleObservation") ObservationDemo observation,
                                     BindingResult resultat,
                                     Model model, RedirectAttributes redirectAttributes) {

        Optional<EnseignantDemo> enseignant = donnees.trouverEnseignant(enseignantId);
        Optional<StageDemo> stage = stageDeLEnseignant(enseignantId, stageId);
        if (enseignant.isEmpty() || stage.isEmpty()) {
            return "redirect:/espace-enseignant";
        }

        if (resultat.hasErrors()) {
            remplirPageSuivi(model, enseignant.get(), stage.get());
            return "espace-enseignant/suivi";
        }

        observation.setId(prochainIdObservation++);
        observation.setStageId(stageId);
        observation.setDate(LocalDate.now());   // date du jour automatique
        donnees.getObservations().add(observation);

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

        donnees.getEtapes().stream()
                .filter(e -> e.getId().equals(etapeId) && e.getStageId().equals(stageId))
                .findFirst()
                .ifPresent(e -> {
                    e.setValidee(!e.isValidee());   // on inverse : validée <-> non validée
                    redirectAttributes.addFlashAttribute("message",
                            e.isValidee() ? "Étape validée !" : "Validation annulée.");
                });

        return "redirect:/espace-enseignant/" + enseignantId + "/stages/" + stageId + "#etapes";
    }
}