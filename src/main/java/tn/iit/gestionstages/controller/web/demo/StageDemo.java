package tn.iit.gestionstages.controller.web.demo;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// CLASSE TEMPORAIRE : sera remplacée par l'entité Stage du membre 3
public class StageDemo {

    private Long id;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 200, message = "Le sujet ne doit pas dépasser 200 caractères")
    private String sujet;

    @NotNull(message = "La date de début est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFin;

    @NotBlank(message = "Le statut est obligatoire")
    private String statut;          // EN_ATTENTE, EN_COURS ou TERMINE

    @NotNull(message = "Choisissez un étudiant")
    private Long etudiantId;        // comme une clé étrangère

    @NotNull(message = "Choisissez une entreprise")
    private Long entrepriseId;      // comme une clé étrangère

    private Long enseignantId;      // FACULTATIF : affecté par l'administrateur

    // Noms à afficher dans le tableau (remplis par le contrôleur)
    private String etudiantNom;
    private String entrepriseNom;
    private String enseignantNom;

    // Constructeur vide : obligatoire pour les formulaires
    public StageDemo() {
    }

    public StageDemo(Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, String statut,
                     Long etudiantId, Long entrepriseId, Long enseignantId) {
        this.id = id;
        this.sujet = sujet;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
        this.etudiantId = etudiantId;
        this.entrepriseId = entrepriseId;
        this.enseignantId = enseignantId;
    }

    // Texte du statut affiché à l'utilisateur
    public String getStatutLibelle() {
        if ("EN_COURS".equals(statut)) return "En cours";
        if ("TERMINE".equals(statut)) return "Terminé";
        return "En attente";
    }

    // Couleur du badge Bootstrap selon le statut
    public String getStatutCouleur() {
        if ("EN_COURS".equals(statut)) return "text-bg-primary";
        if ("TERMINE".equals(statut)) return "text-bg-success";
        return "text-bg-secondary";
    }

    // Getters
    public Long getId() { return id; }
    public String getSujet() { return sujet; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public String getStatut() { return statut; }
    public Long getEtudiantId() { return etudiantId; }
    public Long getEntrepriseId() { return entrepriseId; }
    public Long getEnseignantId() { return enseignantId; }
    public String getEtudiantNom() { return etudiantNom; }
    public String getEntrepriseNom() { return entrepriseNom; }
    public String getEnseignantNom() { return enseignantNom; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setSujet(String sujet) { this.sujet = sujet; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public void setEntrepriseId(Long entrepriseId) { this.entrepriseId = entrepriseId; }
    public void setEnseignantId(Long enseignantId) { this.enseignantId = enseignantId; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }
    public void setEntrepriseNom(String entrepriseNom) { this.entrepriseNom = entrepriseNom; }
    public void setEnseignantNom(String enseignantNom) { this.enseignantNom = enseignantNom; }
}