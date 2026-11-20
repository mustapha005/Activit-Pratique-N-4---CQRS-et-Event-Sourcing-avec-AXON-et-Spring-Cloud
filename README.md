# Activité Pratique N°4 — CQRS et Event Sourcing avec Axon et Spring Cloud

**Étudiant : MUSTAPHA AARAB**

[Dépôt de MUSTAPHA AARAB](https://github.com/mustapha005/Activit-Pratique-N-4---CQRS-et-Event-Sourcing-avec-AXON-et-Spring-Cloud)

Application de gestion de comptes bancaires : création, activation, crédit, débit, changement de statut,
relevé d'opérations et suivi en temps réel (SSE). Le projet met en pratique les patterns **Event Sourcing**
et **CQRS** avec **Spring Boot**, **Axon Framework** et **Axon Server**.

Cette adaptation reprend le code et les captures du [projet d'Aya Agrigah](https://github.com/Agrigah/Activit-Pratique-N-4---CQRS-et-Event-Sourcing-avec-AXON-et-Spring-Cloud).
La provenance et la révision importée sont précisées dans [ATTRIBUTION.md](ATTRIBUTION.md).

## Architecture

- **Command Side** : les requêtes REST deviennent des commandes envoyées par le `CommandGateway`.
  L'agrégat `AccountAggregate` vérifie les règles métier (fonction de décision) et publie des événements.
  Son état est reconstruit par les `@EventSourcingHandler` (fonction d'évolution).
- **Query Side** : l'`AccountEventHandler` projette les événements dans une base relationnelle de lecture
  (entités JPA `Account` et `AccountOperation`). Les consultations passent par le `QueryGateway` et l'`AccountQueryHandler`.
- **Temps réel** : `QueryUpdateEmitter` et `Flux<AccountOperation>` poussent chaque opération vers le client (SSE).
- **Axon Server** : event store et broker de messages, connecté à l'application par gRPC (port 8124).

## Technologies

Java 21, Spring Boot 3.4.2, Axon Framework 4.10.3, Spring Data JPA, PostgreSQL 15, Project Reactor, SpringDoc OpenAPI, Lombok, Docker Compose.

## Règles métier

- Le solde initial ne peut pas être négatif.
- Les montants de crédit et de débit doivent être positifs.
- Un crédit ou un débit n'est possible que sur un compte `ACTIVATED`.
- Un débit est refusé si le solde est insuffisant.
- Un changement de statut vers le statut déjà actuel est refusé.

## Lancement

Prérequis : **JDK 21**, Maven et Docker Compose. Vérifier le JDK utilisé avec `mvn -version`.

1. Démarrer l'infrastructure : `docker compose up -d`
2. Initialiser Axon Server à la première ouverture de http://localhost:8024 : laisser **Start standalone node**, puis **Complete**.
3. Compiler le projet : `mvn clean package`
4. Lancer l'application : `mvn spring-boot:run`
5. Ouvrir Swagger UI : http://localhost:8081/swagger-ui.html

Swagger affiche le titre **CQRS et Event Sourcing - MUSTAPHA AARAB**.
L'application s'enregistre auprès d'Axon Server sous le nom `mustapha-aarab-cqrs-axon`.

| Service | URL |
|---|---|
| Application / Swagger UI | http://localhost:8081/swagger-ui.html |
| Console Axon Server | http://localhost:8024 |
| pgAdmin | http://localhost:8080 (admin@admin.com / admin) |

## Endpoints

| Méthode | URL | Corps |
|---|---|---|
| POST | `/commands/account/create` | `{"initialBalance":1000,"currency":"MAD"}` |
| PUT | `/commands/account/credit` | `{"accountId":"...","amount":500,"currency":"MAD"}` |
| PUT | `/commands/account/debit` | `{"accountId":"...","amount":200,"currency":"MAD"}` |
| PUT | `/commands/account/updateStatus` | `{"accountId":"...","status":"SUSPENDED"}` |
| GET | `/commands/account/eventStore/{accountId}` | |
| GET | `/queries/account/all` | |
| GET | `/queries/account/statement/{accountId}` | |
| GET | `/queries/account/watch` | flux SSE |

## Captures d'écran

Les cinq captures ci-dessous proviennent du dépôt source d'Aya Agrigah et sont conservées sans modification.
Elles illustrent son exécution du projet ; les identifiants, dates et noms techniques visibles correspondent à cette exécution.

### Swagger UI : endpoints de commande et de lecture
![Swagger UI](docs/images/01-swagger-endpoints.png)

### Création d'un compte
La réponse (200) contient l'identifiant du compte créé.

![Création d'un compte](docs/images/02-swagger-create.png)

### Axon Server : initialisation
À la première ouverture, choisir « Start standalone node ».

![Installation d'Axon Server](docs/images/03-axon-installation.png)

### Axon Server : application connectée
Dans cette capture du dépôt source, l'application `demo-event-sourcing-cqrs-axon` est connectée au nœud via le contexte `default`.

![Overview Axon Server](docs/images/04-axon-overview.png)

### Axon Server : événements dans l'Event Store
Chaque création de compte produit `AccountCreatedEvent` (séquence 0) puis `AccountActivatedEvent` (séquence 1).

![Événements dans Axon Server](docs/images/05-axon-search-events.png)

## Problèmes documentés dans le projet source et solutions

| Problème | Cause | Solution |
|---|---|---|
| 72 erreurs « cannot find symbol » (getters, `builder()`, `log`) | Depuis le JDK 23, `javac` n'exécute plus les processeurs d'annotations du classpath, donc Lombok ne génère rien | Déclarer Lombok dans `annotationProcessorPaths` du `maven-compiler-plugin`, ou utiliser le JDK 21 |
| `Connection to localhost:5432 refused` | PostgreSQL non démarré | `docker compose up -d postgres pgadmin` |
| « The aggregate was not found in the event store » | Identifiant de compte inexistant dans la requête | Utiliser l'UUID renvoyé par `/create` |
| Console Axon Server vide | Event store neuf, les anciens comptes sont dans PostgreSQL | Créer de nouveaux comptes après la connexion à Axon Server |
