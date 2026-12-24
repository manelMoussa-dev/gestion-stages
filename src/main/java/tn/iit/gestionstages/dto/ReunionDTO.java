package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import tn.iit.gestionstages.controller.web.demo.ReunionDemo;

// Réunion de suivi
public class ReunionDTO {

    private Long id;
    private LocalDate date;
    private String compteRendu;

    public ReunionDTO() {
    }

    public ReunionDTO(ReunionDemo r) {
        this.id = r.getId();
        this.date = r.getDate();
        this.compteRendu = r.getCompteRendu();
    }

    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getCompteRendu() { return compteRendu; }

    public void setId(Long id) { this.id = id; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
}
