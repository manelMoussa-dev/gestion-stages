package tn.iit.gestionstages.controller.web.demo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

// ⚠️ CLASSE TEMPORAIRE : "armoire commune" des données d'exemple.
// Sera remplacée par les services du membre 3 (EtudiantService, StageService...).
@Component
public class DonneesDemo {

    private final List<EtudiantDemo> etudiants = new ArrayList<>(List.of(
        new EtudiantDemo(1L, "Moussa", "Manel", "manel.moussa@iit.tn", "ING3-IA"),
        new EtudiantDemo(2L, "Maalej", "Sabrine", "sabrine.maalej@iit.tn", "ING3-IA"),
        new EtudiantDemo(3L, "Feki", "Mohamed Amin", "mohamedamin.feki@iit.tn", "ING3-IA")
    ));

    private final List<EnseignantDemo> enseignants = new ArrayList<>(List.of(
        new EnseignantDemo(1L, "Ben Salem", "Karim", "karim.bensalem@iit.tn", "Intelligence Artificielle"),
        new EnseignantDemo(2L, "Jaziri", "Leila", "leila.jaziri@iit.tn", "Génie Logiciel"),
        new EnseignantDemo(3L, "Hammami", "Nabil", "nabil.hammami@iit.tn", "Big Data")
    ));

    private final List<EntrepriseDemo> entreprises = new ArrayList<>(List.of(
        new EntrepriseDemo(1L, "TechNova", "Route de Tunis km 5, Sfax", "Développement logiciel", "contact@technova.tn"),
        new EntrepriseDemo(2L, "DataSphere", "Centre Urbain Nord, Tunis", "Data et Intelligence Artificielle", "rh@datasphere.tn"),
        new EntrepriseDemo(3L, "NetSecure", "Avenue Habib Bourguiba, Sousse", "Réseaux et Cybersécurité", "stage@netsecure.tn")
    ));

    private final List<StageDemo> stages = new ArrayList<>(List.of(
        new StageDemo(1L, "Chatbot RAG pour l'orientation des étudiants",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), "EN_COURS", 1L, 2L, 1L),
        new StageDemo(2L, "Application web de gestion des ressources humaines",
                LocalDate.of(2027, 2, 15), LocalDate.of(2027, 7, 15), "EN_ATTENTE", 2L, 1L, null),
        new StageDemo(3L, "Plateforme de détection d'intrusions réseau",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 1), "EN_COURS", 3L, 3L, 1L)
    ));

    // 📅 Réunions de suivi
    private final List<ReunionDemo> reunions = new ArrayList<>(List.of(
        new ReunionDemo(1L, 1L, LocalDate.of(2027, 2, 10),
                "Présentation du sujet, définition du planning et des livrables."),
        new ReunionDemo(2L, 1L, LocalDate.of(2027, 3, 5),
                "Revue de l'état de l'art sur le RAG. Choix du modèle d'embeddings validé.")
    ));

    // 💬 Observations de l'encadrant
    private final List<ObservationDemo> observations = new ArrayList<>(List.of(
        new ObservationDemo(1L, 1L, LocalDate.of(2027, 3, 5),
                "Bon travail de recherche bibliographique, bien structuré.",
                "Ajouter une comparaison chiffrée entre au moins 3 bases vectorielles.")
    ));

    // ✅ Étapes de progression (déclarées par l'étudiant)
    private final List<EtapeDemo> etapes = new ArrayList<>(List.of(
        new EtapeDemo(1L, 1L, "Étude bibliographique", "État de l'art sur le RAG et les LLM", 100, true),
        new EtapeDemo(2L, 1L, "Conception de l'architecture", "Diagrammes et choix techniques", 100, true),
        new EtapeDemo(3L, 1L, "Développement du prototype", "Indexation des documents et chatbot", 60, false),
        new EtapeDemo(4L, 1L, "Rédaction du rapport", "Rapport de stage final", 10, false),
        new EtapeDemo(5L, 3L, "Analyse des besoins", "Étude du réseau de l'entreprise", 100, true),
        new EtapeDemo(6L, 3L, "Choix des outils IDS", "Comparaison Snort / Suricata", 80, false)
    ));

    // Livrables déposés par l'étudiant
    private final List<LivrableDemo> livrables = new ArrayList<>();

    public List<EtudiantDemo> getEtudiants() { return etudiants; }
    public List<EnseignantDemo> getEnseignants() { return enseignants; }
    public List<EntrepriseDemo> getEntreprises() { return entreprises; }
    public List<StageDemo> getStages() { return stages; }
    public List<ReunionDemo> getReunions() { return reunions; }
    public List<ObservationDemo> getObservations() { return observations; }
    public List<EtapeDemo> getEtapes() { return etapes; }
    public List<LivrableDemo> getLivrables() { return livrables; }

    // 🔎 Chercher un enseignant par son id
    public Optional<EnseignantDemo> trouverEnseignant(Long id) {
        return enseignants.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    // 🏷️ Remplir les noms d'un stage à partir des id (étudiant, entreprise, enseignant)
    public void completerNoms(StageDemo s) {
        s.setEtudiantNom(etudiants.stream()
                .filter(e -> e.getId().equals(s.getEtudiantId()))
                .map(e -> e.getPrenom() + " " + e.getNom())
                .findFirst().orElse("—"));

        s.setEntrepriseNom(entreprises.stream()
                .filter(e -> e.getId().equals(s.getEntrepriseId()))
                .map(e -> e.getNom())
                .findFirst().orElse("—"));

        s.setEnseignantNom(enseignants.stream()
                .filter(e -> e.getId().equals(s.getEnseignantId()))
                .map(e -> e.getPrenom() + " " + e.getNom())
                .findFirst().orElse(null));
    }
}