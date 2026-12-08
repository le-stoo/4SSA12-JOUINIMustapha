# Ateliers 4 & 5 — Docker, Docker Compose, Jenkins et SonarQube

Environnement utilisé : Ubuntu 24.04 sous **WSL2** (Windows), Jenkins sur le port **8090**,
Docker Engine installé dans Ubuntu, SonarQube dans un conteneur Docker (port **9000**).

| Outil | Adresse |
|---|---|
| Jenkins | http://localhost:8090 |
| SonarQube | http://localhost:9000 |
| Application (frontend Angular) | http://localhost:4200 |
| API (backend Spring Boot) | http://localhost:8089/entreprise/all |

> Le port 8080 est déjà utilisé sur Windows (Oracle XML DB) : Jenkins est donc sur 8090
> et le backend est publié sur 8089.

---

## Atelier 4 — Docker & Docker Compose

### Fichiers ajoutés

| Fichier | Rôle |
|---|---|
| `backend/Dockerfile` | Image du backend : `eclipse-temurin:17-jre-alpine` + le `.jar` construit par Maven |
| `frontend/Dockerfile` | Image du frontend en 2 étapes : compilation Angular (`node:24-alpine`) puis service par Nginx (`nginx:alpine`) |
| `frontend/nginx.conf` | Nginx sert l'application Angular et redirige les appels API vers le conteneur `backend` |
| `docker-compose.yml` | Lance les 3 services : `mysqldb`, `backend`, `frontend` |
| `Jenkinsfile` | Pipeline : récupération du code → tests → `.jar` → images Docker → `docker compose up` → vérification |

### Respect des contraintes

| Contrainte | Où |
|---|---|
| Backend démarre après la base | `depends_on: mysqldb: condition: service_healthy` (healthcheck `mysqladmin ping`) |
| Frontend démarre après le backend | `depends_on: [backend]` |
| Volume persistant pour la base | volume nommé `mysql_data` monté sur `/var/lib/mysql` |
| Réseau Docker dédié | réseau `devops-net` (bridge) partagé par les 3 services |

### Lancer à la main (dans Ubuntu)

```bash
cd backend && mvn package -DskipTests && cd ..
docker compose up -d --build     # construit les images et lance les 3 conteneurs
docker compose ps                # état des conteneurs
docker compose logs -f backend   # logs du backend
docker compose down              # arrête tout (les données MySQL restent dans le volume)
```

### Push Docker Hub (optionnel)

Le stage « Push Docker Hub » ne s'exécute que si on coche le paramètre `PUSH_DOCKERHUB`
(« Build with Parameters ») et qu'un credential Jenkins `dockerhub-credentials`
(type *Username with password*) existe.

---

## Atelier 5 — SonarQube dans Jenkins

### Ce qui a été mis en place

1. **SonarQube** lancé dans Docker (port 9000) :
   `docker start sonarqube` pour le relancer (ne pas refaire `docker run`).
2. **Projet SonarQube** : clé `gestion-projets`, nom `AppGestionDesProjets`, méthode Maven, token généré.
3. **Jenkins** :
   - plugins *SonarQube Scanner* et *Blue Ocean* ;
   - *Administrer Jenkins → Configurer le système → SonarQube servers* : nom `SonarQube`,
     URL `http://localhost:9000`, token stocké dans le credential Jenkins `sonar-token` ;
   - *Administrer Jenkins → Tools → SonarQube Scanner* : installation `SonarScanner`.
4. **Webhook SonarQube → Jenkins** (*Administration → Configuration → Webhooks*) :
   `http://host.docker.internal:8090/sonarqube-webhook/` — c'est ce qui permet au stage
   *Quality Gate* de recevoir le résultat.
5. **Job `Pipeline-SonarQube`** (script dans `jenkins/Jenkinsfile-sonarqube`) avec les stages
   **GIT → Build → Tests → SonarQube → Quality Gate → Package**.

### pom.xml

- `sonar.host.url`, `sonar.projectKey` dans `<properties>` ;
- **le token n'est pas dans le pom.xml** (il serait visible sur GitHub) : Jenkins l'injecte via
  `withSonarQubeEnv('SonarQube')` ;
- plugin **JaCoCo** : rapport de couverture `target/site/jacoco/jacoco.xml` lu par SonarQube ;
- dépendance **H2** (scope test) + `src/test/resources/application.properties` : les tests
  tournent sur une base en mémoire, sans MySQL.

### Tests unitaires ajoutés

21 tests (JUnit 5 + Mockito) : les 4 services (`*ServiceImplTest`), les 4 contrôleurs
(`ControllersTest`) et le test de démarrage Spring (`BackendApplicationTests`).

### Partie 5 — Résultats

Voir la section « Résultats SonarQube » ci-dessous (remplie après l'analyse).
