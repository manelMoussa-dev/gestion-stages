package tn.iit.gestionstages.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.IntrouvableException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Validated
@Transactional(readOnly = true)
public class StageService {

    public static final String DATES_INVALIDES = "La date de fin doit être après la date de début";

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final EnseignantRepository enseignantRepository;

    public StageService(StageRepository stageRepository, EtudiantRepository etudiantRepository,
                        EntrepriseRepository entrepriseRepository, EnseignantRepository enseignantRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.enseignantRepository = enseignantRepository;
    }

    public List<Stage> lister() {
        return stageRepository.findAll(Sort.by("id"));
    }

    public List<Stage> listerParEtudiant(Long etudiantId) {
        return stageRepository.findByEtudiantIdOrderById(etudiantId);
    }

    public List<Stage> listerParEnseignant(Long enseignantId) {
        return stageRepository.findByEnseignantIdOrderById(enseignantId);
    }

    public Optional<Stage> trouver(Long id) {
        return stageRepository.findById(id);
    }

    // Comme trouver(), mais l'absence est une erreur
    public Stage obtenir(Long id) {
        return trouver(id).orElseThrow(() -> new IntrouvableException("Stage introuvable"));
    }

    // Le stage doit exister ET être encadré par CET enseignant
    public Optional<Stage> trouverPourEnseignant(Long stageId, Long enseignantId) {
        return stageRepository.findByIdAndEnseignantId(stageId, enseignantId);
    }

    // Règle : la date de fin est strictement après la date de début
    public boolean datesValides(LocalDate debut, LocalDate fin) {
        return fin.isAfter(debut);
    }

    // enseignantId est facultatif (null = pas encore affecté)
    @Transactional
    public Stage creer(@Valid Stage donnees, Long etudiantId, Long entrepriseId, Long enseignantId) {
        Stage stage = new Stage();
        remplir(stage, donnees, etudiantId, entrepriseId, enseignantId);
        return stageRepository.save(stage);
    }

    @Transactional
    public Stage modifier(Long id, @Valid Stage donnees, Long etudiantId, Long entrepriseId, Long enseignantId) {
        Stage stage = obtenir(id);
        remplir(stage, donnees, etudiantId, entrepriseId, enseignantId);
        return stage;
    }

    // Supprime aussi les étapes, livrables, observations et réunions du stage (cascade)
    @Transactional
    public void supprimer(Long id) {
        stageRepository.delete(obtenir(id));
    }

    private void remplir(Stage stage, Stage donnees, Long etudiantId, Long entrepriseId, Long enseignantId) {
        if (!datesValides(donnees.getDateDebut(), donnees.getDateFin())) {
            throw new RegleMetierException(DATES_INVALIDES);
        }
        stage.setEtudiant(etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new RegleMetierException("Étudiant introuvable")));
        stage.setEntreprise(entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new RegleMetierException("Entreprise introuvable")));
        stage.setEnseignant(enseignantId == null ? null : enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new RegleMetierException("Enseignant introuvable")));
        stage.setSujet(donnees.getSujet());
        stage.setDateDebut(donnees.getDateDebut());
        stage.setDateFin(donnees.getDateFin());
        stage.setStatut(donnees.getStatut());
    }
}
