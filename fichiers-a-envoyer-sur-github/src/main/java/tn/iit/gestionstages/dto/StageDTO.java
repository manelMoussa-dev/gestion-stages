package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.entity.Stage;

// Données d'un stage échangées en JSON
public class StageDTO {

    private Long id;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 200, message = "Le sujet ne doit pas dépasser 200 caractères")
    private String sujet;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    @NotBlank(message = "Le statut est obligatoire")
    @Pattern(regexp = "EN_ATTENTE|EN_COURS|TERMINE", message = "Statut inconnu")
    private String statut;

    @NotNull(message = "Choisissez un étudiant")
    private Long etudiantId;

    @NotNull(message = "Choisissez une entreprise")
    private Long entrepriseId;

    private Long enseignantId;
    private String etudiantNom;
    private String entrepriseNom;
    private String enseignantNom;

    public StageDTO() {
    }

    public StageDTO(Stage s) {
        this.id = s.getId();
        this.sujet = s.getSujet();
        this.dateDebut = s.getDateDebut();
        this.dateFin = s.getDateFin();
        this.statut = s.getStatut().name();
        this.etudiantId = s.getEtudiant().getId();
        this.entrepriseId = s.getEntreprise().getId();
        this.enseignantId = s.getEnseignant() == null ? null : s.getEnseignant().getId();
        this.etudiantNom = s.getEtudiant().getPrenom() + " " + s.getEtudiant().getNom();
        this.entrepriseNom = s.getEntreprise().getNom();
        this.enseignantNom = s.getEnseignant() == null ? null
                : s.getEnseignant().getPrenom() + " " + s.getEnseignant().getNom();
    }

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
