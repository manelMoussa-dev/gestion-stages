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

// Observation de l'encadrant sur un stage
@Entity
@Table(name = "observations")
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    // remplie automatiquement (date du jour)
    @Column(name = "date_observation", nullable = false)
    private LocalDate date;

    @NotBlank(message = "L'observation est obligatoire")
    @Size(max = 1000, message = "L'observation ne doit pas dépasser 1000 caractères")
    @Column(nullable = false, length = 1000)
    private String contenu;

    @Size(max = 1000, message = "La recommandation ne doit pas dépasser 1000 caractères")
    @Column(length = 1000)
    private String recommandation;

    // Constructeur vide : obligatoire pour JPA et pour les formulaires
    public Observation() {
    }

    public Observation(String contenu, String recommandation) {
        this.contenu = contenu;
        this.recommandation = recommandation;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public LocalDate getDate() { return date; }
    public String getContenu() { return contenu; }
    public String getRecommandation() { return recommandation; }

    public void setId(Long id) { this.id = id; }
    public void setStage(Stage stage) { this.stage = stage; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public void setRecommandation(String recommandation) { this.recommandation = recommandation; }
}
