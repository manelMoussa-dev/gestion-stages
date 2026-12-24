package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.gestionstages.controller.web.demo.EtudiantDemo;

// Données d'un étudiant échangées en JSON
public class EtudiantDTO {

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

    public EtudiantDTO() {
    }

    public EtudiantDTO(EtudiantDemo e) {
        this.id = e.getId();
        this.nom = e.getNom();
        this.prenom = e.getPrenom();
        this.email = e.getEmail();
        this.classe = e.getClasse();
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getClasse() { return classe; }

    public void setId(Long id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setEmail(String email) { this.email = email; }
    public void setClasse(String classe) { this.classe = classe; }
}
