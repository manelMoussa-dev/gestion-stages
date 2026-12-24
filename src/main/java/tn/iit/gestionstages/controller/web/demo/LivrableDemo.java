package tn.iit.gestionstages.controller.web.demo;

import java.time.LocalDate;

// CLASSE TEMPORAIRE : sera remplacée par l'entité Livrable du membre 3
public class LivrableDemo {

    private Long id;
    private Long stageId;
    private String titre;
    private String lien;
    private LocalDate dateDepot;

    public LivrableDemo() {
    }

    public LivrableDemo(Long id, Long stageId, String titre, String lien, LocalDate dateDepot) {
        this.id = id;
        this.stageId = stageId;
        this.titre = titre;
        this.lien = lien;
        this.dateDepot = dateDepot;
    }

    public Long getId() { return id; }
    public Long getStageId() { return stageId; }
    public String getTitre() { return titre; }
    public String getLien() { return lien; }
    public LocalDate getDateDepot() { return dateDepot; }

    public void setId(Long id) { this.id = id; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setLien(String lien) { this.lien = lien; }
    public void setDateDepot(LocalDate dateDepot) { this.dateDepot = dateDepot; }
}
