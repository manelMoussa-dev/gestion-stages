package tn.iit.gestionstages.controller.web.demo;

// ⚠️ CLASSE TEMPORAIRE : sera remplacée par l'entité Etudiant du membre 3
public class EtudiantDemo {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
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