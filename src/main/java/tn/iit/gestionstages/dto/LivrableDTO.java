package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import tn.iit.gestionstages.controller.web.demo.LivrableDemo;

// Lien vers un livrable déposé par l'étudiant
public class LivrableDTO {

    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    @NotBlank(message = "Le lien est obligatoire")
    @Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
    private String lien;

    private LocalDate dateDepot;

    public LivrableDTO() {
    }

    public LivrableDTO(LivrableDemo l) {
        this.id = l.getId();
        this.titre = l.getTitre();
        this.lien = l.getLien();
        this.dateDepot = l.getDateDepot();
    }

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getLien() { return lien; }
    public LocalDate getDateDepot() { return dateDepot; }

    public void setId(Long id) { this.id = id; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setLien(String lien) { this.lien = lien; }
    public void setDateDepot(LocalDate dateDepot) { this.dateDepot = dateDepot; }
}
