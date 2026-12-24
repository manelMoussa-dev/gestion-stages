package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EnseignantDemo;
import tn.iit.gestionstages.dto.EnseignantDTO;

// Service web REST pour les enseignants
@RestController
@RequestMapping("/api/enseignants")
public class EnseignantRestController {

    private final DonneesDemo donnees;
    private long prochainId = 1000;

    public EnseignantRestController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    // Chercher un enseignant par son id (erreur 404 si l'id n'existe pas)
    private EnseignantDemo trouver(Long id) {
        return donnees.getEnseignants().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant introuvable"));
    }

    // GET http://localhost:8080/api/enseignants
    @GetMapping
    public List<EnseignantDTO> getAllEnseignants() {
        return donnees.getEnseignants().stream().map(EnseignantDTO::new).toList();
    }

    // GET http://localhost:8080/api/enseignants/1
    @GetMapping("/{id}")
    public EnseignantDTO getEnseignant(@PathVariable Long id) {
        return new EnseignantDTO(trouver(id));
    }

    // POST http://localhost:8080/api/enseignants
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDTO saveEnseignant(@Valid @RequestBody EnseignantDTO dto) {
        EnseignantDemo enseignant = new EnseignantDemo();
        enseignant.setId(prochainId++);
        copier(dto, enseignant);
        donnees.getEnseignants().add(enseignant);
        return new EnseignantDTO(enseignant);
    }

    // PUT http://localhost:8080/api/enseignants/1
    @PutMapping("/{id}")
    public EnseignantDTO updateEnseignant(@PathVariable Long id, @Valid @RequestBody EnseignantDTO dto) {
        EnseignantDemo enseignant = trouver(id);
        copier(dto, enseignant);
        return new EnseignantDTO(enseignant);
    }

    // DELETE http://localhost:8080/api/enseignants/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEnseignant(@PathVariable Long id) {
        donnees.getEnseignants().remove(trouver(id));
    }

    // Copier les champs du DTO
    private void copier(EnseignantDTO dto, EnseignantDemo enseignant) {
        enseignant.setNom(dto.getNom());
        enseignant.setPrenom(dto.getPrenom());
        enseignant.setEmail(dto.getEmail());
        enseignant.setSpecialite(dto.getSpecialite());
    }
}
