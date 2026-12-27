package tn.iit.gestionstages.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.service.SuiviService;

// Pages Thymeleaf et API REST branchées sur les services, avec les données d'exemple
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class IntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private StageService stageService;
    @Autowired private SuiviService suiviService;

    private Long stageId;
    private Long etudiantId;
    private Long entrepriseId;
    private Long enseignantId;

    @BeforeEach
    void premierStageDExemple() {
        Stage stage = stageService.lister().getFirst();
        stageId = stage.getId();
        etudiantId = stage.getEtudiant().getId();
        entrepriseId = stage.getEntreprise().getId();
        enseignantId = stage.getEnseignant().getId();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/etudiants", "/etudiants/nouveau", "/enseignants", "/enseignants/nouveau",
            "/entreprises", "/entreprises/nouveau", "/stages", "/stages/nouveau", "/statistiques", "/espace-enseignant"})
    void lesPagesSAffichent(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk());
    }

    @Test
    void lesPagesDeModificationEtDeSuiviSAffichent() throws Exception {
        mvc.perform(get("/etudiants/{id}/modifier", etudiantId)).andExpect(status().isOk());
        mvc.perform(get("/enseignants/{id}/modifier", enseignantId)).andExpect(status().isOk());
        mvc.perform(get("/entreprises/{id}/modifier", entrepriseId)).andExpect(status().isOk());
        mvc.perform(get("/stages/{id}/modifier", stageId)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Chatbot RAG")));
        mvc.perform(get("/espace-enseignant/{id}", enseignantId)).andExpect(status().isOk());
        mvc.perform(get("/espace-enseignant/{e}/stages/{s}", enseignantId, stageId)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Manel Moussa")))
                .andExpect(content().string(containsString("50 %")));
    }

    @Test
    void leFormulaireStageAjouteEtVerifieLesDates() throws Exception {
        int avant = stageService.lister().size();

        mvc.perform(post("/stages").param("sujet", "Nouveau").param("statut", "EN_ATTENTE")
                        .param("dateDebut", "2027-02-01").param("dateFin", "2027-01-01")
                        .param("etudiantId", etudiantId.toString()).param("entrepriseId", entrepriseId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(StageService.DATES_INVALIDES)));
        mvc.perform(post("/stages").param("id", "").param("sujet", "Nouveau").param("statut", "EN_ATTENTE")
                        .param("dateDebut", "2027-02-01").param("dateFin", "2027-05-01")
                        .param("etudiantId", etudiantId.toString()).param("entrepriseId", entrepriseId.toString())
                        .param("enseignantId", ""))
                .andExpect(redirectedUrl("/stages")).andExpect(flash().attributeExists("message"));

        assertThat(stageService.lister()).hasSize(avant + 1);
    }

    @Test
    void uneErreurMetierRevientSurLaListeAvecUnMessage() throws Exception {
        mvc.perform(post("/etudiants/{id}/supprimer", etudiantId))
                .andExpect(redirectedUrl("/etudiants")).andExpect(flash().attributeExists("erreur"));
        mvc.perform(post("/stages/{id}/supprimer", 999_999))
                .andExpect(redirectedUrl("/stages")).andExpect(flash().attribute("erreur", "Stage introuvable"));
    }

    @Test
    void lEnseignantAjouteUneReunionEtUneObservation() throws Exception {
        String suivi = "/espace-enseignant/" + enseignantId + "/stages/" + stageId;

        mvc.perform(post(suivi + "/reunions").param("date", "2027-04-01").param("compteRendu", "Point d'avril"))
                .andExpect(redirectedUrl(suivi + "#reunions"));
        mvc.perform(post(suivi + "/observations").param("contenu", "Très bien").param("recommandation", ""))
                .andExpect(redirectedUrl(suivi + "#observations"));

        mvc.perform(get("/api/stages/{id}/reunions", stageId)).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get("/api/stages/{id}/observations", stageId)).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void lEnseignantModifieEtSupprimeUneReunion() throws Exception {
        String suivi = "/espace-enseignant/" + enseignantId + "/stages/" + stageId;
        Long id = suiviService.ajouterReunion(stageId, new Reunion(LocalDate.of(2027, 4, 1), "Avant")).getId();

        mvc.perform(get(suivi + "/reunions/{id}/modifier", id)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Modifier la réunion")))
                .andExpect(content().string(containsString("value=\"2027-04-01\"")));
        mvc.perform(post(suivi + "/reunions").param("id", id.toString()).param("date", "2027-04-02").param("compteRendu", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Le compte rendu est obligatoire")))
                .andExpect(content().string(containsString("Modifier la réunion")));
        mvc.perform(post(suivi + "/reunions").param("id", id.toString()).param("date", "2027-04-02").param("compteRendu", "Après"))
                .andExpect(redirectedUrl(suivi + "#reunions"));
        assertThat(suiviService.obtenirReunion(stageId, id).getCompteRendu()).isEqualTo("Après");
        assertThat(suiviService.listerReunions(stageId)).hasSize(3);

        // un autre enseignant ne peut pas y toucher
        mvc.perform(post("/espace-enseignant/{e}/stages/{s}/reunions/{r}/supprimer", 999_999, stageId, id))
                .andExpect(redirectedUrl("/espace-enseignant"));
        assertThat(suiviService.listerReunions(stageId)).hasSize(3);

        mvc.perform(post(suivi + "/reunions/{id}/supprimer", id)).andExpect(redirectedUrl(suivi + "#reunions"));
        assertThat(suiviService.listerReunions(stageId)).hasSize(2);
        mvc.perform(get(suivi + "/reunions/{id}/modifier", id)).andExpect(redirectedUrl("/espace-enseignant"))
                .andExpect(flash().attribute("erreur", "Réunion introuvable"));
    }

    @Test
    void lApiRenvoieLeStageAvecLesNoms() throws Exception {
        mvc.perform(get("/api/etudiants/{id}/stages", etudiantId)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].etudiantNom").value("Manel Moussa"))
                .andExpect(jsonPath("$[0].statut").value("EN_COURS"))
                .andExpect(jsonPath("$[0].enseignantNom").value("Karim Ben Salem"));
    }

    @Test
    void lApiTraduitLesErreursEnJson() throws Exception {
        mvc.perform(get("/api/stages/999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Stage introuvable"));
        mvc.perform(delete("/api/etudiants/{id}", etudiantId)).andExpect(status().isConflict());
        mvc.perform(post("/api/stages").contentType(MediaType.APPLICATION_JSON).content("""
                        {"sujet":"X","dateDebut":"2027-02-01","dateFin":"2027-05-01","statut":"EN_COURS",
                         "etudiantId":999999,"entrepriseId":%d}""".formatted(entrepriseId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Étudiant introuvable"));
        // plus long que la colonne : refusé proprement au lieu d'une erreur 500
        mvc.perform(post("/api/stages/{id}/etapes", stageId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"" + "a".repeat(201) + "\",\"pourcentage\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le titre ne doit pas dépasser 200 caractères"));
    }

    @Test
    void uneEtapeValideeEstRefuseeParLApi() throws Exception {
        Long etapeValidee = JsonPath.<Number>read(
                mvc.perform(get("/api/stages/{id}/etapes", stageId)).andReturn().getResponse().getContentAsString(),
                "$[0].id").longValue();

        mvc.perform(put("/api/stages/{s}/etapes/{e}", stageId, etapeValidee).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Modif\",\"pourcentage\":10}"))
                .andExpect(status().isConflict());
    }
}
