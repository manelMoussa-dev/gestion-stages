package tn.iit.gestionstages.controller.web.demo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// ⚠️ CLASSE TEMPORAIRE : sera remplacée par l'entité Etudiant du membre 3
public class EtudiantDemo {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    private String email;

    @NotBlank(message = "La classe est obligatoire")
    private String classe;

    // Constructeur vide : obligatoire pour les formulaires
    public EtudiantDemo() {
    }

    public EtudiantDemo(Long id, String nom, String prenom, String email, String classe) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.classe = classe;
    }

    // Getters : pour LIRE les valeurs (affichage)
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getClasse() { return classe; }

    // Setters : pour ÉCRIRE les valeurs (formulaire)
    public void setId(Long id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setEmail(String email) { this.email = email; }
    public void setClasse(String classe) { this.classe = classe; }
}