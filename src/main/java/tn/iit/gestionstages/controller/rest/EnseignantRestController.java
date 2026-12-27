package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.iit.gestionstages.dto.EnseignantDTO;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.service.EnseignantService;

// Service web REST pour les enseignants
@RestController
@RequestMapping("/api/enseignants")
public class EnseignantRestController {

    private final EnseignantService enseignantService;

    public EnseignantRestController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    // GET http://localhost:8080/api/enseignants
    @GetMapping
    public List<EnseignantDTO> getAllEnseignants() {
        return enseignantService.lister().stream().map(EnseignantDTO::new).toList();
    }

    // GET http://localhost:8080/api/enseignants/1
    @GetMapping("/{id}")
    public EnseignantDTO getEnseignant(@PathVariable Long id) {
        return new EnseignantDTO(enseignantService.obtenir(id));
    }

    // POST http://localhost:8080/api/enseignants
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDTO saveEnseignant(@Valid @RequestBody EnseignantDTO dto) {
        Enseignant enseignant = new Enseignant();
        copier(dto, enseignant);
        return new EnseignantDTO(enseignantService.creer(enseignant));
    }

    // PUT http://localhost:8080/api/enseignants/1
    @PutMapping("/{id}")
    public EnseignantDTO updateEnseignant(@PathVariable Long id, @Valid @RequestBody EnseignantDTO dto) {
        Enseignant enseignant = new Enseignant();
        copier(dto, enseignant);
        return new EnseignantDTO(enseignantService.modifier(id, enseignant));
    }

    // DELETE http://localhost:8080/api/enseignants/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEnseignant(@PathVariable Long id) {
        enseignantService.supprimer(id);
    }

    // Copier les champs du DTO
    private void copier(EnseignantDTO dto, Enseignant enseignant) {
        enseignant.setNom(dto.getNom());
        enseignant.setPrenom(dto.getPrenom());
        enseignant.setEmail(dto.getEmail());
        enseignant.setSpecialite(dto.getSpecialite());
    }
}
