package tn.iit.gestionstages.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.EtapeAvancement;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

// Insère les données d'exemple (celles de l'ancienne classe DonneesDemo) si la base est vide.
// Pour démarrer avec une base vide : app.donnees-exemple=false
@Component
@ConditionalOnProperty(name = "app.donnees-exemple", havingValue = "true", matchIfMissing = true)
public class DonneesInitiales implements CommandLineRunner {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public DonneesInitiales(EtudiantRepository etudiantRepository, EnseignantRepository enseignantRepository,
                            EntrepriseRepository entrepriseRepository, StageRepository stageRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (etudiantRepository.count() + enseignantRepository.count() + entrepriseRepository.count() > 0) {
            return;
        }

        List<Etudiant> etudiants = etudiantRepository.saveAll(List.of(
                new Etudiant("Moussa", "Manel", "manel.moussa@iit.tn", "ING3-IA"),
                new Etudiant("Maalej", "Sabrine", "sabrine.maalej@iit.tn", "ING3-IA"),
                new Etudiant("Feki", "Mohamed Amin", "mohamedamin.feki@iit.tn", "ING3-IA")));

        List<Enseignant> enseignants = enseignantRepository.saveAll(List.of(
                new Enseignant("Ben Salem", "Karim", "karim.bensalem@iit.tn", "Intelligence Artificielle"),
                new Enseignant("Jaziri", "Leila", "leila.jaziri@iit.tn", "Génie Logiciel"),
                new Enseignant("Hammami", "Nabil", "nabil.hammami@iit.tn", "Big Data")));

        List<Entreprise> entreprises = entrepriseRepository.saveAll(List.of(
                new Entreprise("TechNova", "Route de Tunis km 5, Sfax", "Développement logiciel", "contact@technova.tn"),
                new Entreprise("DataSphere", "Centre Urbain Nord, Tunis", "Data et Intelligence Artificielle", "rh@datasphere.tn"),
                new Entreprise("NetSecure", "Avenue Habib Bourguiba, Sousse", "Réseaux et Cybersécurité", "stage@netsecure.tn")));

        Stage chatbot = new Stage("Chatbot RAG pour l'orientation des étudiants",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), StatutStage.EN_COURS);
        affecter(chatbot, etudiants.get(0), entreprises.get(1), enseignants.get(0));
        etape(chatbot, "Étude bibliographique", "État de l'art sur le RAG et les LLM", 100, true);
        etape(chatbot, "Conception de l'architecture", "Diagrammes et choix techniques", 100, true);
        etape(chatbot, "Développement du prototype", "Indexation des documents et chatbot", 60, false);
        etape(chatbot, "Rédaction du rapport", "Rapport de stage final", 10, false);
        reunion(chatbot, LocalDate.of(2027, 2, 10),
                "Présentation du sujet, définition du planning et des livrables.");
        reunion(chatbot, LocalDate.of(2027, 3, 5),
                "Revue de l'état de l'art sur le RAG. Choix du modèle d'embeddings validé.");
        Observation observation = new Observation("Bon travail de recherche bibliographique, bien structuré.",
                "Ajouter une comparaison chiffrée entre au moins 3 bases vectorielles.");
        observation.setDate(LocalDate.of(2027, 3, 5));
        observation.setStage(chatbot);
        chatbot.getObservations().add(observation);

        Stage rh = new Stage("Application web de gestion des ressources humaines",
                LocalDate.of(2027, 2, 15), LocalDate.of(2027, 7, 15), StatutStage.EN_ATTENTE);
        affecter(rh, etudiants.get(1), entreprises.get(0), null);

        Stage intrusions = new Stage("Plateforme de détection d'intrusions réseau",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 1), StatutStage.EN_COURS);
        affecter(intrusions, etudiants.get(2), entreprises.get(2), enseignants.get(0));
        etape(intrusions, "Analyse des besoins", "Étude du réseau de l'entreprise", 100, true);
        etape(intrusions, "Choix des outils IDS", "Comparaison Snort / Suricata", 80, false);

        // les étapes, réunions et observations sont enregistrées en cascade
        stageRepository.saveAll(List.of(chatbot, rh, intrusions));
    }

    private void affecter(Stage stage, Etudiant etudiant, Entreprise entreprise, Enseignant enseignant) {
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        stage.setEnseignant(enseignant);
    }

    private void etape(Stage stage, String titre, String description, int pourcentage, boolean validee) {
        EtapeAvancement etape = new EtapeAvancement(titre, description, pourcentage);
        etape.setValidee(validee);
        etape.setStage(stage);
        stage.getEtapes().add(etape);
    }

    private void reunion(Stage stage, LocalDate date, String compteRendu) {
        Reunion reunion = new Reunion(date, compteRendu);
        reunion.setStage(stage);
        stage.getReunions().add(reunion);
    }
}
