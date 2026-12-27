package tn.iit.gestionstages.entity;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Réunion de suivi entre l'encadrant et l'étudiant
@Entity
@Table(name = "reunions")
public class Reunion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @NotNull(message = "La date de la réunion est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "date_reunion", nullable = false)
    private LocalDate date;

    @NotBlank(message = "Le compte rendu est obligatoire")
    @Size(max = 1000, message = "Le compte rendu ne doit pas dépasser 1000 caractères")
    @Column(nullable = false, length = 1000)
    private String compteRendu;

    // Constructeur vide : obligatoire pour JPA et pour les formulaires
    public Reunion() {
    }

    public Reunion(LocalDate date, String compteRendu) {
        this.date = date;
        this.compteRendu = compteRendu;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public LocalDate getDate() { return date; }
    public String getCompteRendu() { return compteRendu; }

    public void setId(Long id) { this.id = id; }
    public void setStage(Stage stage) { this.stage = stage; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
}
