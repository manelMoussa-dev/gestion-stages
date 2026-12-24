package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EntrepriseDemo;
import tn.iit.gestionstages.dto.EntrepriseDTO;

// Service web REST pour les entreprises
@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseRestController {

    private final DonneesDemo donnees;
    private long prochainId = 1000;

    public EntrepriseRestController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    // Chercher une entreprise par son id (erreur 404 si l'id n'existe pas)
    private EntrepriseDemo trouver(Long id) {
        return donnees.getEntreprises().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entreprise introuvable"));
    }

    // GET http://localhost:8080/api/entreprises
    @GetMapping
    public List<EntrepriseDTO> getAllEntreprises() {
        return donnees.getEntreprises().stream().map(EntrepriseDTO::new).toList();
    }

    // GET http://localhost:8080/api/entreprises/1
    @GetMapping("/{id}")
    public EntrepriseDTO getEntreprise(@PathVariable Long id) {
        return new EntrepriseDTO(trouver(id));
    }

    // POST http://localhost:8080/api/entreprises
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO saveEntreprise(@Valid @RequestBody EntrepriseDTO dto) {
        EntrepriseDemo entreprise = new EntrepriseDemo();
        entreprise.setId(prochainId++);
        copier(dto, entreprise);
        donnees.getEntreprises().add(entreprise);
        return new EntrepriseDTO(entreprise);
    }

    // PUT http://localhost:8080/api/entreprises/1
    @PutMapping("/{id}")
    public EntrepriseDTO updateEntreprise(@PathVariable Long id, @Valid @RequestBody EntrepriseDTO dto) {
        EntrepriseDemo entreprise = trouver(id);
        copier(dto, entreprise);
        return new EntrepriseDTO(entreprise);
    }

    // DELETE http://localhost:8080/api/entreprises/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEntreprise(@PathVariable Long id) {
        donnees.getEntreprises().remove(trouver(id));
    }

    // Copier les champs du DTO
    private void copier(EntrepriseDTO dto, EntrepriseDemo entreprise) {
        entreprise.setNom(dto.getNom());
        entreprise.setAdresse(dto.getAdresse());
        entreprise.setSecteur(dto.getSecteur());
        entreprise.setEmail(dto.getEmail());
    }
}
