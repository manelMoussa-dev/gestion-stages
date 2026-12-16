package tn.iit.gestionstages.controller.web.demo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// ⚠️ CLASSE TEMPORAIRE : sera remplacée par l'entité Entreprise du membre 3
public class EntrepriseDemo {

    private Long id;

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    private String nom;

    @NotBlank(message = "L'adresse est obligatoire")
    @Size(max = 200, message = "L'adresse ne doit pas dépasser 200 caractères")
    private String adresse;

    @NotBlank(message = "Le secteur est obligatoire")
    private String secteur;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    private String email;

    // Constructeur vide : obligatoire pour les formulaires
    public EntrepriseDemo() {
    }

    public EntrepriseDemo(Long id, String nom, String adresse, String secteur, String email) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.secteur = secteur;
        this.email = email;
    }

    // Getters
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getAdresse() { return adresse; }
    public String getSecteur() { return secteur; }
    public String getEmail() { return email; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public void setSecteur(String secteur) { this.secteur = secteur; }
    public void setEmail(String email) { this.email = email; }
}