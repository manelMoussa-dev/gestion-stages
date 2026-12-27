package tn.iit.gestionstages.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import tn.iit.gestionstages.entity.EtapeAvancement;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.ConflitException;
import tn.iit.gestionstages.exception.IntrouvableException;
import tn.iit.gestionstages.repository.EtapeAvancementRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;

// Suivi d'un stage : étapes et livrables (étudiant), réunions et observations (enseignant)
@Service
@Validated
@Transactional(readOnly = true)
public class SuiviService {

    private final StageRepository stageRepository;
    private final EtapeAvancementRepository etapeRepository;
    private final LivrableRepository livrableRepository;
    private final ObservationRepository observationRepository;
    private final ReunionRepository reunionRepository;

    public SuiviService(StageRepository stageRepository, EtapeAvancementRepository etapeRepository,
                        LivrableRepository livrableRepository, ObservationRepository observationRepository,
                        ReunionRepository reunionRepository) {
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
        this.livrableRepository = livrableRepository;
        this.observationRepository = observationRepository;
        this.reunionRepository = reunionRepository;
    }

    // ===== Étapes d'avancement =====

    public List<EtapeAvancement> listerEtapes(Long stageId) {
        verifierStage(stageId);
        return etapeRepository.findByStageIdOrderById(stageId);
    }

    // Une nouvelle étape n'est jamais validée d'avance
    @Transactional
    public EtapeAvancement ajouterEtape(Long stageId, @Valid EtapeAvancement etape) {
        etape.setId(null);
        etape.setStage(obtenirStage(stageId));
        etape.setValidee(false);
        return etapeRepository.save(etape);
    }

    // Une étape validée par l'enseignant ne peut plus être modifiée par l'étudiant
    @Transactional
    public EtapeAvancement modifierEtape(Long stageId, Long etapeId, @Valid EtapeAvancement donnees) {
        EtapeAvancement etape = obtenirEtape(stageId, etapeId);
        if (etape.isValidee()) {
            throw new ConflitException("Cette étape est déjà validée");
        }
        etape.setTitre(donnees.getTitre());
        etape.setDescription(donnees.getDescription());
        etape.setPourcentage(donnees.getPourcentage());
        return etape;
    }

    // L'enseignant valide l'étape, ou annule sa validation
    @Transactional
    public EtapeAvancement basculerValidation(Long stageId, Long etapeId) {
        EtapeAvancement etape = obtenirEtape(stageId, etapeId);
        etape.setValidee(!etape.isValidee());
        return etape;
    }

    // ===== Livrables =====

    public List<Livrable> listerLivrables(Long stageId) {
        verifierStage(stageId);
        return livrableRepository.findByStageIdOrderById(stageId);
    }

    @Transactional
    public Livrable deposerLivrable(Long stageId, @Valid Livrable livrable) {
        livrable.setId(null);
        livrable.setStage(obtenirStage(stageId));
        livrable.setDateDepot(LocalDate.now());
        return livrableRepository.save(livrable);
    }

    @Transactional
    public void supprimerLivrable(Long stageId, Long livrableId) {
        livrableRepository.delete(livrableRepository.findByIdAndStageId(livrableId, stageId)
                .orElseThrow(() -> new IntrouvableException("Livrable introuvable")));
    }

    // ===== Observations =====

    public List<Observation> listerObservations(Long stageId) {
        verifierStage(stageId);
        return observationRepository.findByStageIdOrderById(stageId);
    }

    @Transactional
    public Observation ajouterObservation(Long stageId, @Valid Observation observation) {
        observation.setId(null);
        observation.setStage(obtenirStage(stageId));
        observation.setDate(LocalDate.now());   // date du jour automatique
        return observationRepository.save(observation);
    }

    // ===== Réunions =====

    public List<Reunion> listerReunions(Long stageId) {
        verifierStage(stageId);
        return reunionRepository.findByStageIdOrderById(stageId);
    }

    @Transactional
    public Reunion ajouterReunion(Long stageId, @Valid Reunion reunion) {
        reunion.setId(null);
        reunion.setStage(obtenirStage(stageId));
        return reunionRepository.save(reunion);
    }

    public Reunion obtenirReunion(Long stageId, Long reunionId) {
        return reunionRepository.findByIdAndStageId(reunionId, stageId)
                .orElseThrow(() -> new IntrouvableException("Réunion introuvable"));
    }

    @Transactional
    public Reunion modifierReunion(Long stageId, Long reunionId, @Valid Reunion donnees) {
        Reunion reunion = obtenirReunion(stageId, reunionId);
        reunion.setDate(donnees.getDate());
        reunion.setCompteRendu(donnees.getCompteRendu());
        return reunion;
    }

    @Transactional
    public void supprimerReunion(Long stageId, Long reunionId) {
        reunionRepository.delete(obtenirReunion(stageId, reunionId));
    }

    // ===== Outils =====

    private void verifierStage(Long stageId) {
        if (!stageRepository.existsById(stageId)) {
            throw new IntrouvableException("Stage introuvable");
        }
    }

    private Stage obtenirStage(Long stageId) {
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new IntrouvableException("Stage introuvable"));
    }

    private EtapeAvancement obtenirEtape(Long stageId, Long etapeId) {
        return etapeRepository.findByIdAndStageId(etapeId, stageId)
                .orElseThrow(() -> new IntrouvableException("Étape introuvable"));
    }
}
