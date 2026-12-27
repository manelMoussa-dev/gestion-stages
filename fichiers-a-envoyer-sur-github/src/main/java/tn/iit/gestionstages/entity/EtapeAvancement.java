package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Étape d'avancement déclarée par l'étudiant et validée par l'enseignant
@Entity
@Table(name = "etapes_avancement")
public class EtapeAvancement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    @Column(nullable = false, length = 200)
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    @Column(length = 1000)
    private String description;

    @Min(value = 0, message = "Le pourcentage doit être entre 0 et 100")
    @Max(value = 100, message = "Le pourcentage doit être entre 0 et 100")
    @Column(nullable = false)
    private int pourcentage;

    @Column(nullable = false)
    private boolean validee;

    // Constructeur vide : obligatoire pour JPA et pour les formulaires
    public EtapeAvancement() {
    }

    public EtapeAvancement(String titre, String description, int pourcentage) {
        this.titre = titre;
        this.description = description;
        this.pourcentage = pourcentage;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public int getPourcentage() { return pourcentage; }
    public boolean isValidee() { return validee; }

    public void setId(Long id) { this.id = id; }
    public void setStage(Stage stage) { this.stage = stage; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setDescription(String description) { this.description = description; }
    public void setPourcentage(int pourcentage) { this.pourcentage = pourcentage; }
    public void setValidee(boolean validee) { this.validee = validee; }
}
