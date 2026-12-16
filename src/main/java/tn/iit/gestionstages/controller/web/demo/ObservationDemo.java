package tn.iit.gestionstages.controller.web.demo;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// ⚠️ CLASSE TEMPORAIRE : sera remplacée par l'entité Observation du membre 3
public class ObservationDemo {

    private Long id;
    private Long stageId;
    private LocalDate date;          // remplie automatiquement (date du jour)

    @NotBlank(message = "L'observation est obligatoire")
    @Size(max = 1000, message = "L'observation ne doit pas dépasser 1000 caractères")
    private String contenu;

    @Size(max = 1000, message = "La recommandation ne doit pas dépasser 1000 caractères")
    private String recommandation;   // facultative

    public ObservationDemo() {
    }

    public ObservationDemo(Long id, Long stageId, LocalDate date, String contenu, String recommandation) {
        this.id = id;
        this.stageId = stageId;
        this.date = date;
        this.contenu = contenu;
        this.recommandation = recommandation;
    }

    public Long getId() { return id; }
    public Long getStageId() { return stageId; }
    public LocalDate getDate() { return date; }
    public String getContenu() { return contenu; }
    public String getRecommandation() { return recommandation; }

    public void setId(Long id) { this.id = id; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public void setRecommandation(String recommandation) { this.recommandation = recommandation; }
}