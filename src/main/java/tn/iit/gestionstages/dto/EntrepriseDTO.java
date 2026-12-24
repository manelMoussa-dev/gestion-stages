package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import tn.iit.gestionstages.controller.web.demo.EntrepriseDemo;

// Données d'une entreprise échangées en JSON
public class EntrepriseDTO {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;

    @NotBlank(message = "Le secteur est obligatoire")
    private String secteur;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    private String email;

    public EntrepriseDTO() {
    }

    public EntrepriseDTO(EntrepriseDemo e) {
        this.id = e.getId();
        this.nom = e.getNom();
        this.adresse = e.getAdresse();
        this.secteur = e.getSecteur();
        this.email = e.getEmail();
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getAdresse() { return adresse; }
    public String getSecteur() { return secteur; }
    public String getEmail() { return email; }

    public void setId(Long id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public void setSecteur(String secteur) { this.secteur = secteur; }
    public void setEmail(String email) { this.email = email; }
}
