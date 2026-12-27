package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import tn.iit.gestionstages.entity.Observation;

// Observation de l'encadrant
public class ObservationDTO {

    private Long id;
    private LocalDate date;
    private String contenu;
    private String recommandation;

    public ObservationDTO() {
    }

    public ObservationDTO(Observation o) {
        this.id = o.getId();
        this.date = o.getDate();
        this.contenu = o.getContenu();
        this.recommandation = o.getRecommandation();
    }

    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getContenu() { return contenu; }
    public String getRecommandation() { return recommandation; }

    public void setId(Long id) { this.id = id; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public void setRecommandation(String recommandation) { this.recommandation = recommandation; }
}
