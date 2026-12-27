package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

import jakarta.validation.ConstraintViolationException;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.EtapeAvancement;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

// Entités, relations et requêtes. Chaque test est annulé (rollback) à la fin.
@DataJpaTest
class PersistanceTest {

    @Autowired private TestEntityManager em;
    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private StageRepository stageRepository;
    @Autowired private EtapeAvancementRepository etapeRepository;
    @Autowired private LivrableRepository livrableRepository;
    @Autowired private ObservationRepository observationRepository;
    @Autowired private ReunionRepository reunionRepository;

    private Etudiant etudiant;
    private Entreprise entreprise;
    private Enseignant enseignant;
    private Stage stage;

    @BeforeEach
    void preparer() {
        etudiant = em.persist(new Etudiant("Moussa", "Manel", "manel@iit.tn", "ING3-IA"));
        entreprise = em.persist(new Entreprise("TechNova", "Sfax", "Logiciel", "contact@technova.tn"));
        enseignant = em.persist(new Enseignant("Jaziri", "Leila", "leila@iit.tn", "Génie Logiciel"));
        stage = nouveauStage(enseignant);
        em.flush();
        em.clear();   // les lectures suivantes passent vraiment par la base
    }

    private Stage nouveauStage(Enseignant encadrant) {
        Stage s = new Stage("Chatbot", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), StatutStage.EN_COURS);
        s.setEtudiant(etudiant);
        s.setEntreprise(entreprise);
        s.setEnseignant(encadrant);
        return em.persist(s);
    }

    private void ajouterSuivi(Stage s) {
        EtapeAvancement etape = new EtapeAvancement("Conception", null, 50);
        etape.setStage(s);
        em.persist(etape);
        Livrable livrable = new Livrable("Rapport", "https://exemple.tn/rapport");
        livrable.setDateDepot(LocalDate.of(2027, 3, 1));
        livrable.setStage(s);
        em.persist(livrable);
        Observation observation = new Observation("Bon travail", null);
        observation.setDate(LocalDate.of(2027, 3, 2));
        observation.setStage(s);
        em.persist(observation);
        Reunion reunion = new Reunion(LocalDate.of(2027, 3, 3), "Planning");
        reunion.setStage(s);
        em.persist(reunion);
    }

    @Test
    void enregistreEtRelitUnStageAvecSesRelations() {
        Stage relu = stageRepository.findById(stage.getId()).orElseThrow();
        em.clear();   // stage détaché : comme dans un contrôleur, hors transaction

        assertThat(relu.getSujet()).isEqualTo("Chatbot");
        assertThat(relu.getDateFin()).isEqualTo(LocalDate.of(2027, 6, 30));
        assertThat(relu.getStatut()).isEqualTo(StatutStage.EN_COURS);
        assertThat(relu.getEtudiant().getPrenom()).isEqualTo("Manel");
        assertThat(relu.getEntreprise().getNom()).isEqualTo("TechNova");
        assertThat(relu.getEnseignant().getNom()).isEqualTo("Jaziri");
    }

    @Test
    void laListeChargeLesNomsEnUneRequete() {
        List<Stage> stages = stageRepository.findAll(Sort.by("id"));

        assertThat(stages).hasSize(1);
        assertThat(Hibernate.isInitialized(stages.getFirst().getEtudiant())).isTrue();
        assertThat(Hibernate.isInitialized(stages.getFirst().getEntreprise())).isTrue();
        assertThat(Hibernate.isInitialized(stages.getFirst().getEnseignant())).isTrue();
    }

    @Test
    void unStageSansEnseignantResteVisible() {
        Stage sansEncadrant = nouveauStage(null);
        em.flush();
        em.clear();

        assertThat(stageRepository.findAll(Sort.by("id"))).hasSize(2);
        assertThat(stageRepository.findById(sansEncadrant.getId()).orElseThrow().getEnseignant()).isNull();
    }

    @Test
    void chercheLesStagesParEtudiantEtParEnseignant() {
        Long autreId = 999_999L;

        assertThat(stageRepository.findByEtudiantIdOrderById(etudiant.getId())).hasSize(1);
        assertThat(stageRepository.findByEtudiantIdOrderById(autreId)).isEmpty();
        assertThat(stageRepository.findByEnseignantIdOrderById(enseignant.getId())).hasSize(1);
        assertThat(stageRepository.findByIdAndEnseignantId(stage.getId(), enseignant.getId())).isPresent();
        assertThat(stageRepository.findByIdAndEnseignantId(stage.getId(), autreId)).isEmpty();
    }

    @Test
    void supprimerUnStageSupprimeSonSuiviMaisPasLEtudiant() {
        ajouterSuivi(em.find(Stage.class, stage.getId()));
        Stage autre = nouveauStage(null);
        ajouterSuivi(autre);
        em.flush();
        em.clear();

        stageRepository.deleteById(stage.getId());
        em.flush();

        assertThat(stageRepository.findById(stage.getId())).isEmpty();
        assertThat(etapeRepository.findByStageIdOrderById(stage.getId())).isEmpty();
        assertThat(livrableRepository.findByStageIdOrderById(stage.getId())).isEmpty();
        assertThat(observationRepository.findByStageIdOrderById(stage.getId())).isEmpty();
        assertThat(reunionRepository.findByStageIdOrderById(stage.getId())).isEmpty();
        // le suivi de l'autre stage n'est pas touché
        assertThat(etapeRepository.findByStageIdOrderById(autre.getId())).hasSize(1);
        assertThat(etudiantRepository.findById(etudiant.getId())).isPresent();
    }

    @Test
    void laBaseRefuseDeSupprimerUnEtudiantQuiAUnStage() {
        assertThatThrownBy(() -> {
            etudiantRepository.deleteById(etudiant.getId());
            etudiantRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void retirerUnEnseignantLibereSesStages() {
        assertThat(stageRepository.retirerEnseignant(enseignant.getId())).isEqualTo(1);

        assertThat(stageRepository.findById(stage.getId()).orElseThrow().getEnseignant()).isNull();
    }

    @Test
    void uneEntiteInvalideNEstPasEnregistree() {
        assertThatThrownBy(() -> etudiantRepository.saveAndFlush(
                new Etudiant("", "Manel", "pas-un-email", "ING3-IA")))
                .isInstanceOf(ConstraintViolationException.class);
    }
}
