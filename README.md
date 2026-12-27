# Gestion des stages

Application Spring Boot de gestion des stages et du suivi des étudiants :
pages Thymeleaf (SSR), API REST et espace étudiant en JavaScript (CSR).

## Démarrer avec Docker

```bash
docker compose up --build
```

- Application : http://localhost:8080
- Espace étudiant (CSR) : http://localhost:8080/csr/index.html

Les données sont gardées dans le volume `mysql-data`. Pour repartir de zéro : `docker compose down -v`.
Si le port 8080 est déjà pris : `APP_PORT=8081 docker compose up --build`
(sous PowerShell : `$env:APP_PORT=8081; docker compose up --build`).

## Démarrer sans Docker

Il faut Java 21 et un MySQL local sur le port 3306 (utilisateur `root` sans mot de passe,
voir `application.properties`), puis :

```bash
sh mvnw spring-boot:run
```

Sous Windows : `mvnw.cmd spring-boot:run`.

## Tests

```bash
sh mvnw test
```

Les tests utilisent une base H2 en mémoire : MySQL n'est pas nécessaire.

## Organisation du code

| Paquetage | Rôle |
|---|---|
| `entity` | Entités JPA et leurs relations |
| `repository` | Accès à la base (Spring Data JPA) |
| `service` | Règles métier et transactions |
| `exception` | Erreurs métier, traduites en JSON (API) ou en message (pages) |
| `config` | Données d'exemple, insérées si la base est vide (`app.donnees-exemple=false` pour les désactiver) |
| `controller.web` | Pages Thymeleaf |
| `controller.rest`, `dto` | API REST et données échangées en JSON |

## Règles métier

- La date de fin d'un stage est après sa date de début.
- Une étape validée par l'enseignant n'est plus modifiable, sauf si la validation est annulée.
- Un étudiant ou une entreprise qui a un stage ne peut pas être supprimé.
- Supprimer un enseignant conserve ses stages, qui redeviennent « Non affecté ».
- Supprimer un stage supprime aussi ses étapes, livrables, observations et réunions.
