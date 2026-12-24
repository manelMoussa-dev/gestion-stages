package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EtudiantDemo;
import tn.iit.gestionstages.dto.EtudiantDTO;
import tn.iit.gestionstages.dto.StageDTO;

// Service web REST pour les étudiants
@RestController
@RequestMapping("/api/etudiants")
public class EtudiantRestController {

    private final DonneesDemo donnees;
    private long prochainId = 1000;

    public EtudiantRestController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    // Chercher un étudiant par son id (erreur 404 si l'id n'existe pas)
    private EtudiantDemo trouver(Long id) {
        return donnees.getEtudiants().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant introuvable"));
    }

    // GET http://localhost:8080/api/etudiants
    @GetMapping
    public List<EtudiantDTO> getAllEtudiants() {
        return donnees.getEtudiants().stream().map(EtudiantDTO::new).toList();
    }

    // GET http://localhost:8080/api/etudiants/1
    @GetMapping("/{id}")
    public EtudiantDTO getEtudiant(@PathVariable Long id) {
        return new EtudiantDTO(trouver(id));
    }

    // GET http://localhost:8080/api/etudiants/1/stages
    @GetMapping("/{id}/stages")
    public List<StageDTO> getStages(@PathVariable Long id) {
        trouver(id);
        return donnees.getStages().stream()
                .filter(s -> id.equals(s.getEtudiantId()))
                .peek(donnees::completerNoms)
                .map(StageDTO::new)
                .toList();
    }

    // POST http://localhost:8080/api/etudiants
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDTO saveEtudiant(@Valid @RequestBody EtudiantDTO dto) {
        EtudiantDemo etudiant = new EtudiantDemo();
        etudiant.setId(prochainId++);
        copier(dto, etudiant);
        donnees.getEtudiants().add(etudiant);
        return new EtudiantDTO(etudiant);
    }

    // PUT http://localhost:8080/api/etudiants/1
    @PutMapping("/{id}")
    public EtudiantDTO updateEtudiant(@PathVariable Long id, @Valid @RequestBody EtudiantDTO dto) {
        EtudiantDemo etudiant = trouver(id);
        copier(dto, etudiant);
        return new EtudiantDTO(etudiant);
    }

    // DELETE http://localhost:8080/api/etudiants/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEtudiant(@PathVariable Long id) {
        donnees.getEtudiants().remove(trouver(id));
    }

    // Copier les champs du DTO
    private void copier(EtudiantDTO dto, EtudiantDemo etudiant) {
        etudiant.setNom(dto.getNom());
        etudiant.setPrenom(dto.getPrenom());
        etudiant.setEmail(dto.getEmail());
        etudiant.setClasse(dto.getClasse());
    }
}
