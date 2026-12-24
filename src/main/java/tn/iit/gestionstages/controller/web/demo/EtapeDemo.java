package tn.iit.gestionstages.controller.web.demo;

// ⚠️ CLASSE TEMPORAIRE : sera remplacée par l'entité EtapeAvancement du membre 3
public class EtapeDemo {

    private Long id;
    private Long stageId;
    private String titre;
    private String description;
    private int pourcentage;     // avancement déclaré par l'étudiant (0 à 100)
    private boolean validee;     // validée par l'enseignant ?

    public EtapeDemo() {
    }

    public EtapeDemo(Long id, Long stageId, String titre, String description, int pourcentage, boolean validee) {
        this.id = id;
        this.stageId = stageId;
        this.titre = titre;
        this.description = description;
        this.pourcentage = pourcentage;
        this.validee = validee;
    }

    public Long getId() { return id; }
    public Long getStageId() { return stageId; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public int getPourcentage() { return pourcentage; }
    public boolean isValidee() { return validee; }

    public void setId(Long id) { this.id = id; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setDescription(String description) { this.description = description; }
    public void setPourcentage(int pourcentage) { this.pourcentage = pourcentage; }
    public void setValidee(boolean validee) { this.validee = validee; }
}