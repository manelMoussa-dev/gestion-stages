const API = "/api";
const statuts = { EN_ATTENTE: "En attente", EN_COURS: "En cours", TERMINE: "Terminé" };

let stages = [];      // stages de l'étudiant choisi
let stageId = null;   // stage affiché

const choixEtudiant = document.getElementById("choixEtudiant");
const choixStage = document.getElementById("choixStage");

// ===== Appel HTTP vers l'API REST =====
async function appelApi(url, methode = "GET", donnees = null) {
    const options = { method: methode };
    if (donnees != null) {
        options.headers = { "Content-Type": "application/json" };
        options.body = JSON.stringify(donnees);
    }
    const reponse = await fetch(API + url, options);
    if (!reponse.ok) {
        const erreur = await reponse.json().catch(() => ({}));
        throw new Error(erreur.message || "Erreur " + reponse.status);
    }
    if (reponse.status == 204) {
        return null;   // pas de contenu (DELETE)
    }
    return reponse.json();
}

// Exécute une action et affiche le message si elle échoue
async function executer(action) {
    const zone = document.getElementById("erreur");
    zone.classList.add("d-none");
    try {
        await action();
    } catch (e) {
        zone.textContent = e.message;
        zone.classList.remove("d-none");
        zone.scrollIntoView();
    }
}

// ===== Petites fonctions d'affichage =====
function afficher(id, visible) {
    document.getElementById(id).classList.toggle("d-none", !visible);
}

function formatDate(date) {
    return date.split("-").reverse().join("/");   // 2027-02-01 -> 01/02/2027
}

function ajouterOption(select, valeur, texte) {
    const option = document.createElement("option");
    option.value = valeur;
    option.textContent = texte;
    select.appendChild(option);
}

function ajouterCellule(ligne, contenu) {
    const cellule = document.createElement("td");
    cellule.append(contenu);
    ligne.appendChild(cellule);
}

function creerBouton(texte, couleur, action) {
    const bouton = document.createElement("button");
    bouton.textContent = texte;
    bouton.className = "btn btn-sm " + couleur;
    bouton.onclick = () => executer(action);
    return bouton;
}

// ===== Étudiants et stages =====
async function chargerEtudiants() {
    const etudiants = await appelApi("/etudiants");
    for (const e of etudiants) {
        ajouterOption(choixEtudiant, e.id, e.prenom + " " + e.nom);
    }
}

async function chargerStages() {
    afficher("contenu", false);
    afficher("aucunStage", false);
    choixStage.innerHTML = "";
    choixStage.disabled = true;
    const etudiantId = choixEtudiant.value;
    if (etudiantId == "") {
        return;
    }
    const resultat = await appelApi("/etudiants/" + etudiantId + "/stages");
    if (etudiantId != choixEtudiant.value) {
        return;   // un autre étudiant a été choisi entre-temps
    }
    stages = resultat;
    if (stages.length == 0) {
        afficher("aucunStage", true);
        return;
    }
    for (const s of stages) {
        ajouterOption(choixStage, s.id, s.sujet);
    }
    choixStage.disabled = false;
    await afficherStage();
}

async function afficherStage() {
    const stage = stages.find(s => s.id == choixStage.value);
    stageId = stage.id;
    document.getElementById("sujet").textContent = stage.sujet;
    document.getElementById("entreprise").textContent = stage.entrepriseNom;
    document.getElementById("encadrant").textContent = stage.enseignantNom || "Non affecté";
    document.getElementById("periode").textContent =
        formatDate(stage.dateDebut) + " - " + formatDate(stage.dateFin);
    document.getElementById("statut").textContent = statuts[stage.statut];

    await chargerEtapes();
    await chargerLivrables();
    await chargerObservations();
    await chargerReunions();
    afficher("contenu", true);
}

// ===== Étapes d'avancement =====
async function chargerEtapes() {
    const etapes = await appelApi("/stages/" + stageId + "/etapes");
    const liste = document.getElementById("listeEtapes");
    liste.innerHTML = "";
    for (const e of etapes) {
        const ligne = document.createElement("tr");
        ajouterCellule(ligne, e.titre);
        ajouterCellule(ligne, e.description || "");
        if (e.validee) {
            ajouterCellule(ligne, e.pourcentage);
            ajouterCellule(ligne, "Validée");
        } else {
            const champ = document.createElement("input");
            champ.type = "number";
            champ.min = 0;
            champ.max = 100;
            champ.value = e.pourcentage;
            champ.className = "form-control form-control-sm";
            champ.setAttribute("aria-label", "Avancement de " + e.titre);
            ajouterCellule(ligne, champ);
            ajouterCellule(ligne, creerBouton("Modifier", "btn-outline-primary", async () => {
                await appelApi("/stages/" + stageId + "/etapes/" + e.id, "PUT",
                    { titre: e.titre, description: e.description, pourcentage: Number(champ.value) });
                await chargerEtapes();
            }));
        }
        liste.appendChild(ligne);
    }
}

async function ajouterEtape() {
    await appelApi("/stages/" + stageId + "/etapes", "POST", {
        titre: document.getElementById("titreEtape").value,
        description: document.getElementById("descriptionEtape").value,
        pourcentage: Number(document.getElementById("pourcentageEtape").value)
    });
    document.getElementById("formEtape").reset();
    await chargerEtapes();
}

// ===== Livrables =====
async function chargerLivrables() {
    const livrables = await appelApi("/stages/" + stageId + "/livrables");
    const liste = document.getElementById("listeLivrables");
    liste.innerHTML = "";
    for (const l of livrables) {
        const lien = document.createElement("a");
        lien.href = l.lien;
        lien.target = "_blank";
        lien.textContent = l.lien;

        const ligne = document.createElement("tr");
        ajouterCellule(ligne, l.titre);
        ajouterCellule(ligne, lien);
        ajouterCellule(ligne, formatDate(l.dateDepot));
        ajouterCellule(ligne, creerBouton("Supprimer", "btn-outline-danger", async () => {
            if (confirm("Voulez-vous vraiment supprimer ce livrable ?")) {
                await appelApi("/stages/" + stageId + "/livrables/" + l.id, "DELETE");
                await chargerLivrables();
            }
        }));
        liste.appendChild(ligne);
    }
}

async function ajouterLivrable() {
    await appelApi("/stages/" + stageId + "/livrables", "POST", {
        titre: document.getElementById("titreLivrable").value,
        lien: document.getElementById("lienLivrable").value
    });
    document.getElementById("formLivrable").reset();
    await chargerLivrables();
}

// ===== Observations et réunions =====
function remplirListe(id, textes, messageVide) {
    const liste = document.getElementById(id);
    liste.innerHTML = "";
    if (textes.length == 0) {
        textes = [messageVide];
    }
    for (const texte of textes) {
        const element = document.createElement("li");
        element.className = "list-group-item";
        element.textContent = texte;
        liste.appendChild(element);
    }
}

async function chargerObservations() {
    const observations = await appelApi("/stages/" + stageId + "/observations");
    const textes = observations.map(o => formatDate(o.date) + " : " + o.contenu
        + (o.recommandation ? " Recommandation : " + o.recommandation : ""));
    remplirListe("listeObservations", textes, "Aucune observation.");
}

async function chargerReunions() {
    const reunions = await appelApi("/stages/" + stageId + "/reunions");
    const textes = reunions.map(r => formatDate(r.date) + " : " + r.compteRendu);
    remplirListe("listeReunions", textes, "Aucune réunion.");
}

// ===== Événements =====
choixEtudiant.onchange = () => executer(chargerStages);
choixStage.onchange = () => executer(afficherStage);

document.getElementById("formEtape").onsubmit = (e) => {
    e.preventDefault();   // ne pas recharger la page
    executer(ajouterEtape);
};
document.getElementById("formLivrable").onsubmit = (e) => {
    e.preventDefault();
    executer(ajouterLivrable);
};

executer(chargerEtudiants);
