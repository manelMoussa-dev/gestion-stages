package tn.iit.gestionstages.controller.web.demo;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// ⚠️ CLASSE TEMPORAIRE : sera remplacée par l'entité Reunion du membre 3
public class ReunionDemo {

    private Long id;
    private Long stageId;

    @NotNull(message = "La date de la réunion est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @NotBlank(message = "Le compte rendu est obligatoire")
    @Size(max = 1000, message = "Le compte rendu ne doit pas dépasser 1000 caractères")
    private String compteRendu;

    public ReunionDemo() {
    }

    public ReunionDemo(Long id, Long stageId, LocalDate date, String compteRendu) {
        this.id = id;
        this.stageId = stageId;
        this.date = date;
        this.compteRendu = compteRendu;
    }

    public Long getId() { return id; }
    public Long getStageId() { return stageId; }
    public LocalDate getDate() { return date; }
    public String getCompteRendu() { return compteRendu; }

    public void setId(Long id) { this.id = id; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
}