package tn.iit.gestionstages.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lien vers un livrable déposé par l'étudiant
@Entity
@Table(name = "livrables")
public class Livrable {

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

    @NotBlank(message = "Le lien est obligatoire")
    @Size(max = 1000, message = "Le lien ne doit pas dépasser 1000 caractères")
    @Column(nullable = false, length = 1000)
    private String lien;

    @Column(nullable = false)
    private LocalDate dateDepot;

    // Constructeur vide : obligatoire pour JPA et pour les formulaires
    public Livrable() {
    }

    public Livrable(String titre, String lien) {
        this.titre = titre;
        this.lien = lien;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public String getTitre() { return titre; }
    public String getLien() { return lien; }
    public LocalDate getDateDepot() { return dateDepot; }

    public void setId(Long id) { this.id = id; }
    public void setStage(Stage stage) { this.stage = stage; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setLien(String lien) { this.lien = lien; }
    public void setDateDepot(LocalDate dateDepot) { this.dateDepot = dateDepot; }
}
