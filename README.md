# Donjon Marchand

Projet **Donjon Marchand**, composé d'une API backend et d'une application frontend.

# Conventionals

* feat : ajout d’une nouvelle fonctionnalité
* fix : correction d’un bug
* chore : tâche technique sans impact fonctionnel direct
* docs : modification de la documentation


## Architecture du dépôt

```
.
├── back/
│   └── donjon-marchand/      # API backend (Spring Boot)
├── front/                    # Application frontend
└── README.md
```

| Partie   | Dossier                | Stack                         | URL locale par défaut     |
|----------|------------------------|-------------------------------|---------------------------|
| Backend  | `back/donjon-marchand` | Java 25 · Spring Boot 4.0.0   | http://localhost:8080     |
| Frontend | `front/`               | _à compléter_                 | _à compléter_             |

## Prérequis

| Outil        | Utilisé par | Remarque                                                                 |
|--------------|-------------|--------------------------------------------------------------------------|
| **JDK 25**   | Backend     | `java -version` doit afficher 25                                         |
| Maven        | Backend     | Non nécessaire : le wrapper `mvnw` télécharge la bonne version            |
| _à compléter_| Frontend    | Ex. Node.js / gestionnaire de paquets selon la stack choisie             |

Si plusieurs JDK sont installés (macOS) :

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
```

Un accès Internet est nécessaire lors du premier build (téléchargement des dépendances).

## Démarrage rapide

Lancer chaque partie dans un terminal séparé, depuis la racine du dépôt.

```bash
# Backend
cd back/donjon-marchand
./mvnw spring-boot:run
```

```bash
# Frontend
cd front
# commandes d'installation et de lancement à compléter
```

---

## Backend

API basée sur **Spring Boot 4.0.0** et **Java 25** — package racine : `fr.epsi.donjonmarchand`.

### Stack technique

| Élément     | Version / Détail                               |
|-------------|------------------------------------------------|
| Langage     | Java 25                                        |
| Framework   | Spring Boot 4.0.0                              |
| Build       | Maven 3.10.0 (via le wrapper `mvnw`)           |
| Web         | Spring Web MVC (`spring-boot-starter-webmvc`)  |
| Persistance | Spring Data JPA + base **H2** (en mémoire)     |
| Sécurité    | Spring Security                                |
| Outils      | Console H2 (`spring-boot-h2console`)           |

### Installation et lancement

```bash
cd back/donjon-marchand
chmod +x mvnw                 # macOS / Linux, si nécessaire
./mvnw clean install          # dépendances + compilation + tests (-DskipTests pour ignorer les tests)
./mvnw spring-boot:run        # démarre sur http://localhost:8080
```

Sous Windows, utiliser `mvnw.cmd` à la place de `./mvnw`.

Alternative : lancer le JAR généré par le build :

```bash
java -jar target/donjon-marchand-0.0.1-SNAPSHOT.jar
```

Depuis IntelliJ IDEA : ouvrir le dossier `back/donjon-marchand` (le `pom.xml` est détecté automatiquement), puis exécuter la classe `DonjonMarchandApplication`.

### Authentification (Spring Security)

Aucune configuration de sécurité n'est encore définie : Spring Security applique sa configuration par défaut.
Toutes les routes sont protégées et un utilisateur est généré au démarrage :

- **Identifiant** : `user`
- **Mot de passe** : affiché dans les logs au démarrage (`Using generated security password: ...`)

Pour fixer des identifiants en développement, ajouter dans `application.yaml` :

```yaml
spring:
  security:
    user:
      name: admin
      password: admin
```

> ℹ️ Pour que le frontend puisse appeler l'API, il faudra configurer le **CORS** (origine du serveur de dev du front) dans la configuration Spring Security.

### Base de données H2

La base H2 est **en mémoire** : les données sont perdues à chaque redémarrage.
Pour avoir une URL de base fixe et activer la console H2, compléter `application.yaml` :

```yaml
spring:
  application:
    name: donjon-marchand
  datasource:
    url: jdbc:h2:mem:donjon
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
```

Console : **http://localhost:8080/h2-console** (JDBC URL `jdbc:h2:mem:donjon`, utilisateur `sa`, mot de passe vide).

> ⚠️ Avec Spring Security actif, la console H2 est bloquée par défaut (CSRF et en-tête `X-Frame-Options`). Il faut autoriser `/h2-console/**` dans une classe de configuration `SecurityFilterChain`.

### Structure

```
back/donjon-marchand/
├── mvnw, mvnw.cmd                 # Wrapper Maven
├── pom.xml                        # Dépendances et configuration du build
└── src/
    ├── main/
    │   ├── java/fr/epsi/donjonmarchand/
    │   │   └── DonjonMarchandApplication.java   # Point d'entrée
    │   └── resources/
    │       └── application.yaml                 # Configuration Spring
    └── test/
        └── java/fr/epsi/donjonmarchand/
            └── DonjonMarchandApplicationTests.java
```

### Commandes utiles

| Commande                 | Description                         |
|--------------------------|-------------------------------------|
| `./mvnw clean install`   | Build complet (compilation + tests) |
| `./mvnw spring-boot:run` | Lance l'application                 |
| `./mvnw test`            | Lance les tests                     |
| `./mvnw clean`           | Supprime le dossier `target/`       |
| `./mvnw dependency:tree` | Affiche l'arbre des dépendances     |

---

## Frontend

> 🚧 Le frontend n'est pas encore initialisé. Compléter cette section une fois le projet créé dans `front/`.

### Stack technique

| Élément         | Version / Détail |
|-----------------|------------------|
| Framework       | _à compléter_    |
| Langage         | _à compléter_    |
| Build / Dev     | _à compléter_    |

### Installation et lancement

```bash
cd front
# installer les dépendances
# lancer le serveur de développement
```

### Configuration

- URL de l'API backend : `http://localhost:8080` (à exposer via une variable d'environnement, ex. `.env`).

### Commandes utiles

| Commande       | Description   |
|----------------|---------------|
| _à compléter_  | _à compléter_ |
