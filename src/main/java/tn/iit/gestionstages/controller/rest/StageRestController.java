package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.StageDemo;
import tn.iit.gestionstages.dto.StageDTO;

// Service web REST pour les stages
@RestController
@RequestMapping("/api/stages")
public class StageRestController {

    private final DonneesDemo donnees;
    private long prochainId = 1000;

    public StageRestController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    // Chercher un stage par son id (erreur 404 si l'id n'existe pas)
    private StageDemo trouver(Long id) {
        return donnees.getStages().stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stage introuvable"));
    }

    // Remplir les noms puis convertir en DTO
    private StageDTO convertir(StageDemo stage) {
        donnees.completerNoms(stage);
        return new StageDTO(stage);
    }

    // GET http://localhost:8080/api/stages
    @GetMapping
    public List<StageDTO> getAllStages() {
        return donnees.getStages().stream().map(this::convertir).toList();
    }

    // GET http://localhost:8080/api/stages/1
    @GetMapping("/{id}")
    public StageDTO getStage(@PathVariable Long id) {
        return convertir(trouver(id));
    }

    // POST http://localhost:8080/api/stages
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO saveStage(@Valid @RequestBody StageDTO dto) {
        verifier(dto);
        StageDemo stage = new StageDemo();
        stage.setId(prochainId++);
        copier(dto, stage);
        donnees.getStages().add(stage);
        return convertir(stage);
    }

    // PUT http://localhost:8080/api/stages/1
    @PutMapping("/{id}")
    public StageDTO updateStage(@PathVariable Long id, @Valid @RequestBody StageDTO dto) {
        StageDemo stage = trouver(id);
        verifier(dto);
        copier(dto, stage);
        return convertir(stage);
    }

    // DELETE http://localhost:8080/api/stages/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStage(@PathVariable Long id) {
        donnees.getStages().remove(trouver(id));
    }

    // Vérifier les dates et les id reçus
    private void verifier(StageDTO dto) {
        if (!dto.getDateFin().isAfter(dto.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La date de fin doit être après la date de début");
        }
        if (donnees.getEtudiants().stream().noneMatch(e -> e.getId().equals(dto.getEtudiantId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Étudiant introuvable");
        }
        if (donnees.getEntreprises().stream().noneMatch(e -> e.getId().equals(dto.getEntrepriseId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entreprise introuvable");
        }
        // l'enseignant est facultatif
        if (dto.getEnseignantId() != null && donnees.trouverEnseignant(dto.getEnseignantId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enseignant introuvable");
        }
    }

    // Copier les champs du DTO
    private void copier(StageDTO dto, StageDemo stage) {
        stage.setSujet(dto.getSujet());
        stage.setDateDebut(dto.getDateDebut());
        stage.setDateFin(dto.getDateFin());
        stage.setStatut(dto.getStatut());
        stage.setEtudiantId(dto.getEtudiantId());
        stage.setEntrepriseId(dto.getEntrepriseId());
        stage.setEnseignantId(dto.getEnseignantId());
    }
}
