package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.iit.gestionstages.dto.EtapeDTO;
import tn.iit.gestionstages.dto.LivrableDTO;
import tn.iit.gestionstages.dto.ObservationDTO;
import tn.iit.gestionstages.dto.ReunionDTO;
import tn.iit.gestionstages.entity.EtapeAvancement;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.service.SuiviService;

// Service web REST pour le suivi d'un stage (étapes, livrables, observations, réunions)
@RestController
@RequestMapping("/api/stages/{stageId}")
public class SuiviRestController {

    private final SuiviService suiviService;

    public SuiviRestController(SuiviService suiviService) {
        this.suiviService = suiviService;
    }

    // ===== Étapes d'avancement =====

    // GET http://localhost:8080/api/stages/1/etapes
    @GetMapping("/etapes")
    public List<EtapeDTO> getEtapes(@PathVariable Long stageId) {
        return suiviService.listerEtapes(stageId).stream().map(EtapeDTO::new).toList();
    }

    // POST http://localhost:8080/api/stages/1/etapes
    @PostMapping("/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeDTO saveEtape(@PathVariable Long stageId, @Valid @RequestBody EtapeDTO dto) {
        return new EtapeDTO(suiviService.ajouterEtape(stageId, versEtape(dto)));
    }

    // PUT http://localhost:8080/api/stages/1/etapes/3
    @PutMapping("/etapes/{id}")
    public EtapeDTO updateEtape(@PathVariable Long stageId, @PathVariable Long id,
                                @Valid @RequestBody EtapeDTO dto) {
        return new EtapeDTO(suiviService.modifierEtape(stageId, id, versEtape(dto)));
    }

    // Copier les champs du DTO
    private EtapeAvancement versEtape(EtapeDTO dto) {
        return new EtapeAvancement(dto.getTitre(), dto.getDescription(), dto.getPourcentage());
    }

    // ===== Livrables =====

    // GET http://localhost:8080/api/stages/1/livrables
    @GetMapping("/livrables")
    public List<LivrableDTO> getLivrables(@PathVariable Long stageId) {
        return suiviService.listerLivrables(stageId).stream().map(LivrableDTO::new).toList();
    }

    // POST http://localhost:8080/api/stages/1/livrables
    @PostMapping("/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO saveLivrable(@PathVariable Long stageId, @Valid @RequestBody LivrableDTO dto) {
        Livrable livrable = new Livrable(dto.getTitre(), dto.getLien());
        return new LivrableDTO(suiviService.deposerLivrable(stageId, livrable));
    }

    // DELETE http://localhost:8080/api/stages/1/livrables/1
    @DeleteMapping("/livrables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLivrable(@PathVariable Long stageId, @PathVariable Long id) {
        suiviService.supprimerLivrable(stageId, id);
    }

    // ===== Consultation : observations et réunions de l'encadrant =====

    // GET http://localhost:8080/api/stages/1/observations
    @GetMapping("/observations")
    public List<ObservationDTO> getObservations(@PathVariable Long stageId) {
        return suiviService.listerObservations(stageId).stream().map(ObservationDTO::new).toList();
    }

    // GET http://localhost:8080/api/stages/1/reunions
    @GetMapping("/reunions")
    public List<ReunionDTO> getReunions(@PathVariable Long stageId) {
        return suiviService.listerReunions(stageId).stream().map(ReunionDTO::new).toList();
    }
}
