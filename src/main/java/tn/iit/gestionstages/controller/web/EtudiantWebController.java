package tn.iit.gestionstages.controller.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    // 3) Recevoir le formulaire et enregistrer
    @PostMapping
    public String enregistrer(@ModelAttribute("etudiant") EtudiantDemo etudiant,
                              RedirectAttributes redirectAttributes) {
        etudiant.setId(prochainId++);
        etudiants.add(etudiant);
        redirectAttributes.addFlashAttribute("message", "Étudiant ajouté avec succès !");
        return "redirect:/etudiants";
    }
}