package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.iit.gestionstages.dto.EntrepriseDTO;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.service.EntrepriseService;

// Service web REST pour les entreprises
@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;

    public EntrepriseRestController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    // GET http://localhost:8080/api/entreprises
    @GetMapping
    public List<EntrepriseDTO> getAllEntreprises() {
        return entrepriseService.lister().stream().map(EntrepriseDTO::new).toList();
    }

    // GET http://localhost:8080/api/entreprises/1
    @GetMapping("/{id}")
    public EntrepriseDTO getEntreprise(@PathVariable Long id) {
        return new EntrepriseDTO(entrepriseService.obtenir(id));
    }

    // POST http://localhost:8080/api/entreprises
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO saveEntreprise(@Valid @RequestBody EntrepriseDTO dto) {
        Entreprise entreprise = new Entreprise();
        copier(dto, entreprise);
        return new EntrepriseDTO(entrepriseService.creer(entreprise));
    }

    // PUT http://localhost:8080/api/entreprises/1
    @PutMapping("/{id}")
    public EntrepriseDTO updateEntreprise(@PathVariable Long id, @Valid @RequestBody EntrepriseDTO dto) {
        Entreprise entreprise = new Entreprise();
        copier(dto, entreprise);
        return new EntrepriseDTO(entrepriseService.modifier(id, entreprise));
    }

    // DELETE http://localhost:8080/api/entreprises/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEntreprise(@PathVariable Long id) {
        entrepriseService.supprimer(id);
    }

    // Copier les champs du DTO
    private void copier(EntrepriseDTO dto, Entreprise entreprise) {
        entreprise.setNom(dto.getNom());
        entreprise.setAdresse(dto.getAdresse());
        entreprise.setSecteur(dto.getSecteur());
        entreprise.setEmail(dto.getEmail());
    }
}
