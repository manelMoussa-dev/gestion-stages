package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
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
import tn.iit.gestionstages.exception.ConflitException;
import tn.iit.gestionstages.exception.IntrouvableException;
import tn.iit.gestionstages.exception.RegleMetierException;

// Règles métier des services
@SpringBootTest
@Transactional
class ServicesTest {

    private static final Long INCONNU = 999_999L;

    @Autowired private EtudiantService etudiantService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private StageService stageService;
    @Autowired private SuiviService suiviService;
    @Autowired private EntityManager em;

    private Etudiant etudiant;
    private Entreprise entreprise;
    private Enseignant enseignant;
    private Stage stage;

    @BeforeEach
    void preparer() {
        etudiant = etudiantService.creer(new Etudiant("Feki", "Amin", "amin@iit.tn", "ING3-IA"));
        entreprise = entrepriseService.creer(new Entreprise("NetSecure", "Sousse", "Réseaux", "rh@netsecure.tn"));
        enseignant = enseignantService.creer(new Enseignant("Hammami", "Nabil", "nabil@iit.tn", "Big Data"));
        stage = stageService.creer(donnees(LocalDate.of(2027, 6, 1)),
                etudiant.getId(), entreprise.getId(), enseignant.getId());
    }

    private Stage donnees(LocalDate fin) {
        return new Stage("Détection d'intrusions", LocalDate.of(2027, 2, 1), fin, StatutStage.EN_COURS);
    }

    private void vider() {
        em.flush();
        em.clear();
    }

    @Test
    void creerIgnoreLIdRecu() {
        Etudiant pirate = new Etudiant("Autre", "Nom", "autre@iit.tn", "ING3-IA");
        pirate.setId(etudiant.getId());

        assertThat(etudiantService.creer(pirate).getId()).isNotEqualTo(etudiant.getId());
    }

    @Test
    void modifierEstEnregistreEnBase() {
        etudiantService.modifier(etudiant.getId(), new Etudiant("Feki", "Mohamed", "m@iit.tn", "ING3-GL"));
        vider();

        assertThat(etudiantService.obtenir(etudiant.getId()).getPrenom()).isEqualTo("Mohamed");
        assertThatThrownBy(() -> etudiantService.modifier(INCONNU, new Etudiant("Feki", "M2", "m@iit.tn", "ING3")))
                .isInstanceOf(IntrouvableException.class);
    }

    @Test
    void laDateDeFinDoitEtreApresLaDateDeDebut() {
        Stage memeJour = donnees(LocalDate.of(2027, 2, 1));

        assertThatThrownBy(() -> stageService.creer(memeJour, etudiant.getId(), entreprise.getId(), null))
                .isInstanceOf(RegleMetierException.class).hasMessage(StageService.DATES_INVALIDES);
        assertThatThrownBy(() -> stageService.modifier(stage.getId(), memeJour, etudiant.getId(), entreprise.getId(), null))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unStageExigeUnEtudiantUneEntrepriseEtUnEnseignantExistants() {
        Stage donnees = donnees(LocalDate.of(2027, 6, 1));

        assertThatThrownBy(() -> stageService.creer(donnees, INCONNU, entreprise.getId(), null))
                .isInstanceOf(RegleMetierException.class).hasMessage("Étudiant introuvable");
        assertThatThrownBy(() -> stageService.creer(donnees, etudiant.getId(), INCONNU, null))
                .hasMessage("Entreprise introuvable");
        assertThatThrownBy(() -> stageService.creer(donnees, etudiant.getId(), entreprise.getId(), INCONNU))
                .hasMessage("Enseignant introuvable");
    }

    @Test
    void onNeSupprimePasUnEtudiantOuUneEntrepriseQuiAUnStage() {
        assertThatThrownBy(() -> etudiantService.supprimer(etudiant.getId())).isInstanceOf(ConflitException.class);
        assertThatThrownBy(() -> entrepriseService.supprimer(entreprise.getId())).isInstanceOf(ConflitException.class);

        stageService.supprimer(stage.getId());
        etudiantService.supprimer(etudiant.getId());
        entrepriseService.supprimer(entreprise.getId());
        vider();
        assertThat(etudiantService.trouver(etudiant.getId())).isEmpty();
        assertThat(entrepriseService.trouver(entreprise.getId())).isEmpty();
    }

    @Test
    void supprimerUnEnseignantGardeSesStages() {
        enseignantService.supprimer(enseignant.getId());
        vider();

        assertThat(enseignantService.trouver(enseignant.getId())).isEmpty();
        assertThat(stageService.obtenir(stage.getId()).getEnseignant()).isNull();
    }

    @Test
    void uneNouvelleEtapeNEstPasValidee() {
        EtapeAvancement etape = new EtapeAvancement("Analyse", null, 20);
        etape.setValidee(true);

        assertThat(suiviService.ajouterEtape(stage.getId(), etape).isValidee()).isFalse();
    }

    @Test
    void uneEtapeValideeNEstPlusModifiableJusquALAnnulation() {
        Long id = suiviService.ajouterEtape(stage.getId(), new EtapeAvancement("Analyse", null, 100)).getId();
        EtapeAvancement modif = new EtapeAvancement("Analyse v2", null, 50);

        assertThat(suiviService.basculerValidation(stage.getId(), id).isValidee()).isTrue();
        assertThatThrownBy(() -> suiviService.modifierEtape(stage.getId(), id, modif))
                .isInstanceOf(ConflitException.class);

        assertThat(suiviService.basculerValidation(stage.getId(), id).isValidee()).isFalse();
        assertThat(suiviService.modifierEtape(stage.getId(), id, modif).getTitre()).isEqualTo("Analyse v2");
    }

    @Test
    void lePourcentageEstEntre0Et100() {
        assertThatThrownBy(() -> suiviService.ajouterEtape(stage.getId(), new EtapeAvancement("Analyse", null, 101)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void leSuiviDUnAutreStageEstInaccessible() {
        Stage autre = stageService.creer(donnees(LocalDate.of(2027, 7, 1)), etudiant.getId(), entreprise.getId(), null);
        Long etape = suiviService.ajouterEtape(stage.getId(), new EtapeAvancement("Analyse", null, 20)).getId();
        Long livrable = suiviService.deposerLivrable(stage.getId(), new Livrable("Rapport", "https://a.tn")).getId();

        assertThatThrownBy(() -> suiviService.basculerValidation(autre.getId(), etape))
                .isInstanceOf(IntrouvableException.class);
        assertThatThrownBy(() -> suiviService.supprimerLivrable(autre.getId(), livrable))
                .isInstanceOf(IntrouvableException.class);
        Long reunion = suiviService.ajouterReunion(stage.getId(), new Reunion(LocalDate.of(2027, 3, 1), "Point")).getId();
        assertThatThrownBy(() -> suiviService.supprimerReunion(autre.getId(), reunion))
                .isInstanceOf(IntrouvableException.class);
        assertThatThrownBy(() -> suiviService.listerEtapes(INCONNU)).isInstanceOf(IntrouvableException.class);
    }

    @Test
    void lesDatesDuJourSontAutomatiques() {
        assertThat(suiviService.deposerLivrable(stage.getId(), new Livrable("Rapport", "https://a.tn")).getDateDepot())
                .isEqualTo(LocalDate.now());
        assertThat(suiviService.ajouterObservation(stage.getId(), new Observation("Bien", null)).getDate())
                .isEqualTo(LocalDate.now());
    }
}
