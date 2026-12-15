package tn.iit.gestionstages.controller.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import tn.iit.gestionstages.controller.web.demo.EtudiantDemo;

@Controller
@RequestMapping("/etudiants")
public class EtudiantWebController {

    // ⚠️ Données de  le service du membre 3
	private final List<EtudiantDemo> etudiants = new ArrayList<>(List.of(
	        new EtudiantDemo(1L, "Moussa", "Manel", "manel.moussa@iit.tn", "ING3-IA"),
	        new EtudiantDemo(2L, "Maalej", "Sabrine", "sabrine.maalej@iit.tn", "ING3-IA"),
	        new EtudiantDemo(3L, "Feki", "Mohamed Amin", "mohamedamin.feki@iit.tn", "ING3-IA")
	    ));

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiants);
        return "etudiants/liste";
    }
}