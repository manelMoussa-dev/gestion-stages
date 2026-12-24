package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import tn.iit.gestionstages.controller.web.demo.EtapeDemo;

// Étape d'avancement déclarée par l'étudiant
public class EtapeDTO {

    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    private String description;

    @Min(value = 0, message = "Le pourcentage doit être entre 0 et 100")
    @Max(value = 100, message = "Le pourcentage doit être entre 0 et 100")
    private int pourcentage;

    private boolean validee;

    public EtapeDTO() {
    }

    public EtapeDTO(EtapeDemo e) {
        this.id = e.getId();
        this.titre = e.getTitre();
        this.description = e.getDescription();
        this.pourcentage = e.getPourcentage();
        this.validee = e.isValidee();
    }

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public int getPourcentage() { return pourcentage; }
    public boolean isValidee() { return validee; }

    public void setId(Long id) { this.id = id; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setDescription(String description) { this.description = description; }
    public void setPourcentage(int pourcentage) { this.pourcentage = pourcentage; }
    public void setValidee(boolean validee) { this.validee = validee; }
}
