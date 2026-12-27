package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.iit.gestionstages.dto.StageDTO;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.service.StageService;

// Service web REST pour les stages
@RestController
@RequestMapping("/api/stages")
public class StageRestController {

    private final StageService stageService;

    public StageRestController(StageService stageService) {
        this.stageService = stageService;
    }

    // GET http://localhost:8080/api/stages
    @GetMapping
    public List<StageDTO> getAllStages() {
        return stageService.lister().stream().map(StageDTO::new).toList();
    }

    // GET http://localhost:8080/api/stages/1
    @GetMapping("/{id}")
    public StageDTO getStage(@PathVariable Long id) {
        return new StageDTO(stageService.obtenir(id));
    }

    // POST http://localhost:8080/api/stages
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO saveStage(@Valid @RequestBody StageDTO dto) {
        return new StageDTO(stageService.creer(versStage(dto),
                dto.getEtudiantId(), dto.getEntrepriseId(), dto.getEnseignantId()));
    }

    // PUT http://localhost:8080/api/stages/1
    @PutMapping("/{id}")
    public StageDTO updateStage(@PathVariable Long id, @Valid @RequestBody StageDTO dto) {
        return new StageDTO(stageService.modifier(id, versStage(dto),
                dto.getEtudiantId(), dto.getEntrepriseId(), dto.getEnseignantId()));
    }

    // DELETE http://localhost:8080/api/stages/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStage(@PathVariable Long id) {
        stageService.supprimer(id);
    }

    // Copier les champs du DTO (les dates et les id sont vérifiés par StageService)
    private Stage versStage(StageDTO dto) {
        return new Stage(dto.getSujet(), dto.getDateDebut(), dto.getDateFin(), StatutStage.valueOf(dto.getStatut()));
    }
}
