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
| `Jenkinsfile` | **Le pipeline complet** (Ateliers 4 + 5 dans un seul script, voir plus bas) |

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

Le stage « Push Docker Hub » du pipeline ne s'exécute que si on coche le paramètre `PUSH_DOCKERHUB`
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
   *Quality Gate* de recevoir le résultat. SonarQube 26 bloque par défaut les adresses privées :
   l'adresse `172.17.0.1` (l'hôte Docker, où tourne Jenkins) a été ajoutée dans
   `sonar.validateWebhooks.allowedAddresses`.
5. Les stages demandés par l'atelier (**GIT → Build → Tests → SonarQube → Quality Gate → Package**)
   sont dans le pipeline complet `Pipeline-Complet` (fichier `Jenkinsfile`).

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

### Partie 5 — Résultats (SonarQube Community Build 26.12, analyse du 08/12/2026)

SonarQube 26 utilise le mode « MQR » : *Bugs* = problèmes de **Reliability**,
*Vulnerabilities* = problèmes de **Security**, *Code Smells* = problèmes de **Maintainability**.

| Question | Réponse |
|---|---|
| 1. Statut du Quality Gate | **Passed** (Quality Gate « Sonar way ») |
| 2. Bugs | **0** (note Reliability **A**) |
| 3. Vulnerabilities | **12** (note Security **D**) |
| 4. Code Smells | **0** (note Maintainability **A**) |
| 5. Coverage | **97,1 %** (21 tests, 70 lignes à couvrir) |
| 6. Duplications | **0,0 %** |
| 7. Dette technique | **0 min** de dette de maintenabilité (ratio 0 %) — et ~17 h 20 d'effort estimé pour corriger les 12 vulnérabilités |

Taille du projet analysé : 635 lignes de code (backend Java).

Les 12 vulnérabilités :

- **8 × java:S4684** — « Replace this persistent entity with a simple POJO or DTO object » :
  les méthodes `add` / `update` des 4 contrôleurs reçoivent directement une entité JPA
  (`@RequestBody Entreprise`…). Correction : utiliser des DTO.
- **4 × java:S5122** — « Make sure that enabling CORS is safe here » : `@CrossOrigin("*")`
  autorise tous les sites. Correction : limiter à l'origine du frontend.

Pourquoi le Quality Gate passe malgré la note D : « Sonar way » ne contrôle que le
**nouveau code** ; à la première analyse tout le code est considéré comme existant.

### Bonus réalisé

Un Quality Gate plus strict (`Strict-Atelier5` : *Security rating* doit être A) a été associé
au projet : le pipeline s'arrête au stage **Quality Gate**
(« Quality gate is 'ERROR' », *Package* non exécuté, rien n'est déployé). Le projet a ensuite
été remis sur « Sonar way » et le pipeline est de nouveau vert.

---

## Le pipeline complet (un seul script : `Jenkinsfile`)

Job Jenkins **`Pipeline-Complet`** — le script du `Jenkinsfile` est collé dans *Pipeline script*.

| # | Stage | Ce qu'il fait | Atelier |
|---|---|---|---|
| 1 | GIT | récupère le code depuis GitHub | 4 + 5 |
| 2 | Démarrer SonarQube | `docker start sonarqube` puis attend qu'il soit prêt | 5 |
| 3 | Build | `mvn clean compile` | 5 |
| 4 | Tests | `mvn test` (21 tests + couverture JaCoCo) | 5 |
| 5 | SonarQube | `mvn sonar:sonar` (analyse) | 5 |
| 6 | Quality Gate | attend le verdict ; s'arrête si *Failed* | 5 |
| 7 | Package | `mvn package` → `backend-1.0.0.jar` | 4 + 5 |
| 8 | Build images Docker | `docker compose build` (backend + frontend) | 4 |
| 9 | Déploiement | `docker compose up -d` (MySQL → backend → frontend) | 4 |
| 10 | Vérification | teste l'API, le frontend et le lien Nginx → backend | 4 |
| 11 | Push Docker Hub | optionnel (paramètre `PUSH_DOCKERHUB`) | 4 |

Pour lancer : Jenkins (http://localhost:8090) → `Pipeline-Complet` → **Build Now**
(ou **Build with Parameters**). Vue graphique : **Open Blue Ocean**.
