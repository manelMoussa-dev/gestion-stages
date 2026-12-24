package tn.iit.gestionstages.controller.rest;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tn.iit.gestionstages.controller.web.demo.DonneesDemo;
import tn.iit.gestionstages.controller.web.demo.EtapeDemo;
import tn.iit.gestionstages.controller.web.demo.LivrableDemo;
import tn.iit.gestionstages.dto.EtapeDTO;
import tn.iit.gestionstages.dto.LivrableDTO;
import tn.iit.gestionstages.dto.ObservationDTO;
import tn.iit.gestionstages.dto.ReunionDTO;

// Service web REST pour le suivi d'un stage (étapes, livrables, observations, réunions)
@RestController
@RequestMapping("/api/stages/{stageId}")
public class SuiviRestController {

    private final DonneesDemo donnees;
    private long prochainIdEtape = 1000;
    private long prochainIdLivrable = 1;

    public SuiviRestController(DonneesDemo donnees) {
        this.donnees = donnees;
    }

    private void verifierStage(Long stageId) {
        if (donnees.getStages().stream().noneMatch(s -> s.getId().equals(stageId))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stage introuvable");
        }
    }

    // ===== Étapes d'avancement =====

    // GET http://localhost:8080/api/stages/1/etapes
    @GetMapping("/etapes")
    public List<EtapeDTO> getEtapes(@PathVariable Long stageId) {
        verifierStage(stageId);
        return donnees.getEtapes().stream()
                .filter(e -> e.getStageId().equals(stageId))
                .map(EtapeDTO::new)
                .toList();
    }

    // POST http://localhost:8080/api/stages/1/etapes
    @PostMapping("/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeDTO saveEtape(@PathVariable Long stageId, @Valid @RequestBody EtapeDTO dto) {
        verifierStage(stageId);
        // une nouvelle étape n'est pas encore validée par l'enseignant
        EtapeDemo etape = new EtapeDemo(prochainIdEtape++, stageId, dto.getTitre(),
                dto.getDescription(), dto.getPourcentage(), false);
        donnees.getEtapes().add(etape);
        return new EtapeDTO(etape);
    }

    // PUT http://localhost:8080/api/stages/1/etapes/3
    @PutMapping("/etapes/{id}")
    public EtapeDTO updateEtape(@PathVariable Long stageId, @PathVariable Long id,
                                @Valid @RequestBody EtapeDTO dto) {
        EtapeDemo etape = donnees.getEtapes().stream()
                .filter(e -> e.getId().equals(id) && e.getStageId().equals(stageId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Étape introuvable"));
        if (etape.isValidee()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette étape est déjà validée");
        }
        etape.setTitre(dto.getTitre());
        etape.setDescription(dto.getDescription());
        etape.setPourcentage(dto.getPourcentage());
        return new EtapeDTO(etape);
    }

    // ===== Livrables =====

    // GET http://localhost:8080/api/stages/1/livrables
    @GetMapping("/livrables")
    public List<LivrableDTO> getLivrables(@PathVariable Long stageId) {
        verifierStage(stageId);
        return donnees.getLivrables().stream()
                .filter(l -> l.getStageId().equals(stageId))
                .map(LivrableDTO::new)
                .toList();
    }

    // POST http://localhost:8080/api/stages/1/livrables
    @PostMapping("/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO saveLivrable(@PathVariable Long stageId, @Valid @RequestBody LivrableDTO dto) {
        verifierStage(stageId);
        LivrableDemo livrable = new LivrableDemo(prochainIdLivrable++, stageId, dto.getTitre(),
                dto.getLien(), LocalDate.now());
        donnees.getLivrables().add(livrable);
        return new LivrableDTO(livrable);
    }

    // DELETE http://localhost:8080/api/stages/1/livrables/1
    @DeleteMapping("/livrables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLivrable(@PathVariable Long stageId, @PathVariable Long id) {
        boolean supprime = donnees.getLivrables()
                .removeIf(l -> l.getId().equals(id) && l.getStageId().equals(stageId));
        if (!supprime) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livrable introuvable");
        }
    }

    // ===== Consultation : observations et réunions de l'encadrant =====

    // GET http://localhost:8080/api/stages/1/observations
    @GetMapping("/observations")
    public List<ObservationDTO> getObservations(@PathVariable Long stageId) {
        verifierStage(stageId);
        return donnees.getObservations().stream()
                .filter(o -> o.getStageId().equals(stageId))
                .map(ObservationDTO::new)
                .toList();
    }

    // GET http://localhost:8080/api/stages/1/reunions
    @GetMapping("/reunions")
    public List<ReunionDTO> getReunions(@PathVariable Long stageId) {
        verifierStage(stageId);
        return donnees.getReunions().stream()
                .filter(r -> r.getStageId().equals(stageId))
                .map(ReunionDTO::new)
                .toList();
    }
}
