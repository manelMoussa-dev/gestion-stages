package tn.iit.gestionstages.controller.web.demo;

// ⚠️ CLASSE TEMPORAIRE : sera remplacée par l'entité Etudiant du membre 3
public class EtudiantDemo {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String classe;

    public EtudiantDemo(Long id, String nom, String prenom, String email, String classe) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.classe = classe;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getClasse() { return classe; }
}