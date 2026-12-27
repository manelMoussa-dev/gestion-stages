package tn.iit.gestionstages.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Stage d'un étudiant dans une entreprise, encadré (ou pas encore) par un enseignant
@Entity
@Table(name = "stages")
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 200, message = "Le sujet ne doit pas dépasser 200 caractères")
    @Column(nullable = false, length = 200)
    private String sujet;

    @NotNull(message = "La date de début est obligatoire")
    @Column(nullable = false)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Column(nullable = false)
    private LocalDate dateFin;

    // Stocké en texte (EN_COURS...) et non en nombre : plus lisible dans la base
    @NotNull(message = "Le statut est obligatoire")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatutStage statut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    // Facultatif : affecté plus tard par l'administrateur
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    // Le suivi appartient au stage : il est supprimé avec lui
    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EtapeAvancement> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Livrable> livrables = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reunion> reunions = new ArrayList<>();

    // Constructeur vide : obligatoire pour JPA
    public Stage() {
    }

    public Stage(String sujet, LocalDate dateDebut, LocalDate dateFin, StatutStage statut) {
        this.sujet = sujet;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public String getSujet() { return sujet; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public StatutStage getStatut() { return statut; }
    public Etudiant getEtudiant() { return etudiant; }
    public Entreprise getEntreprise() { return entreprise; }
    public Enseignant getEnseignant() { return enseignant; }
    public List<EtapeAvancement> getEtapes() { return etapes; }
    public List<Livrable> getLivrables() { return livrables; }
    public List<Observation> getObservations() { return observations; }
    public List<Reunion> getReunions() { return reunions; }

    public void setId(Long id) { this.id = id; }
    public void setSujet(String sujet) { this.sujet = sujet; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public void setStatut(StatutStage statut) { this.statut = statut; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public void setEntreprise(Entreprise entreprise) { this.entreprise = entreprise; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }
}
