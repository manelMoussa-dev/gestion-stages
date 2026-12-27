package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Entreprise d'accueil
@Entity
@Table(name = "entreprises")
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, length = 100)
    private String nom;

    @NotBlank(message = "L'adresse est obligatoire")
    @Size(max = 200, message = "L'adresse ne doit pas dépasser 200 caractères")
    @Column(nullable = false, length = 200)
    private String adresse;

    @NotBlank(message = "Le secteur est obligatoire")
    @Size(max = 100, message = "Le secteur ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String secteur;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
    @Column(nullable = false, length = 150)
    private String email;

    // Constructeur vide : obligatoire pour JPA et pour les formulaires
    public Entreprise() {
    }

    public Entreprise(String nom, String adresse, String secteur, String email) {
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
