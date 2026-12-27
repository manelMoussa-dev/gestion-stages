package tn.iit.gestionstages.controller.rest;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.iit.gestionstages.dto.EtudiantDTO;
import tn.iit.gestionstages.dto.StageDTO;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

// Service web REST pour les étudiants
@RestController
@RequestMapping("/api/etudiants")
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final StageService stageService;

    public EtudiantRestController(EtudiantService etudiantService, StageService stageService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
    }

    // GET http://localhost:8080/api/etudiants
    @GetMapping
    public List<EtudiantDTO> getAllEtudiants() {
        return etudiantService.lister().stream().map(EtudiantDTO::new).toList();
    }

    // GET http://localhost:8080/api/etudiants/1
    @GetMapping("/{id}")
    public EtudiantDTO getEtudiant(@PathVariable Long id) {
        return new EtudiantDTO(etudiantService.obtenir(id));
    }

    // GET http://localhost:8080/api/etudiants/1/stages
    @GetMapping("/{id}/stages")
    public List<StageDTO> getStages(@PathVariable Long id) {
        etudiantService.obtenir(id);
        return stageService.listerParEtudiant(id).stream().map(StageDTO::new).toList();
    }

    // POST http://localhost:8080/api/etudiants
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDTO saveEtudiant(@Valid @RequestBody EtudiantDTO dto) {
        Etudiant etudiant = new Etudiant();
        copier(dto, etudiant);
        return new EtudiantDTO(etudiantService.creer(etudiant));
    }

    // PUT http://localhost:8080/api/etudiants/1
    @PutMapping("/{id}")
    public EtudiantDTO updateEtudiant(@PathVariable Long id, @Valid @RequestBody EtudiantDTO dto) {
        Etudiant etudiant = new Etudiant();
        copier(dto, etudiant);
        return new EtudiantDTO(etudiantService.modifier(id, etudiant));
    }

    // DELETE http://localhost:8080/api/etudiants/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEtudiant(@PathVariable Long id) {
        etudiantService.supprimer(id);
    }

    // Copier les champs du DTO
    private void copier(EtudiantDTO dto, Etudiant etudiant) {
        etudiant.setNom(dto.getNom());
        etudiant.setPrenom(dto.getPrenom());
        etudiant.setEmail(dto.getEmail());
        etudiant.setClasse(dto.getClasse());
    }
}
