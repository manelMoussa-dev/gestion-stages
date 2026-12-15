package tn.iit.gestionstages.controller.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.controller.web.demo.EtudiantDemo;

@Controller
@RequestMapping("/etudiants")
public class EtudiantWebController {

    // ⚠️ Données d'exemple TEMPORAIRES (en attendant le service du membre 3)
    private final List<EtudiantDemo> etudiants = new ArrayList<>(List.of(
        new EtudiantDemo(1L, "Moussa", "Manel", "manel.moussa@iit.tn", "ING3-IA"),
        new EtudiantDemo(2L, "Maalej", "Sabrine", "sabrine.maalej@iit.tn", "ING3-IA"),
        new EtudiantDemo(3L, "Feki", "Mohamed Amin", "mohamedamin.feki@iit.tn", "ING3-IA")
    ));
    private long prochainId = 4;

    // Nettoie les champs texte : enlève les espaces, et un champ vide devient null
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // 1) Afficher la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiants);
        return "etudiants/liste";
    }

    // 2) Afficher le formulaire vide
    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("etudiant", new EtudiantDemo());
        return "etudiants/formulaire";
    }

    // 3) Recevoir le formulaire, VÉRIFIER, puis enregistrer
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("etudiant") EtudiantDemo etudiant,
                              BindingResult resultat,
                              RedirectAttributes redirectAttributes) {

        // S'il y a des erreurs : on réaffiche le formulaire avec les messages rouges
        if (resultat.hasErrors()) {
            return "etudiants/formulaire";
        }

        etudiant.setId(prochainId++);
        etudiants.add(etudiant);
        redirectAttributes.addFlashAttribute("message", "Étudiant ajouté avec succès !");
        return "redirect:/etudiants";
    }
}