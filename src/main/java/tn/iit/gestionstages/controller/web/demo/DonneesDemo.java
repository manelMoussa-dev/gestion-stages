package tn.iit.gestionstages.controller.web.demo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
                LocalDate.of(2027, 2, 15), LocalDate.of(2027, 7, 15), "EN_ATTENTE", 2L, 1L, null)
    ));

    public List<EtudiantDemo> getEtudiants() { return etudiants; }
    public List<EnseignantDemo> getEnseignants() { return enseignants; }
    public List<EntrepriseDemo> getEntreprises() { return entreprises; }
    public List<StageDemo> getStages() { return stages; }
}