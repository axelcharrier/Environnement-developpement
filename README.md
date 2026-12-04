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
| Frontend | `front/`               | HTML · JavaScript · Tailwind CSS 4 | http://localhost:5173 |

## Prérequis

| Outil        | Utilisé par | Remarque                                                                 |
|--------------|-------------|--------------------------------------------------------------------------|
| **JDK 25**   | Backend     | `java -version` doit afficher 25                                         |
| Maven        | Backend     | Non nécessaire : le wrapper `mvnw` télécharge la bonne version           |
| **Node.js**  | Frontend    | Version 20.19 ou plus (branche 20), ou 22.12 et plus                     |
| npm          | Frontend    | Installé avec Node.js                                                    |
| docker       | Both        | Version récente                                                          |

Si plusieurs JDK sont installés (macOS) :

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
```

Un accès Internet est nécessaire lors du premier build (téléchargement des dépendances).

## Démarrage rapide

Lancer toute l'application avec docker.

``` bash
cd la-racine du projet
docker compose up -d 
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

Site en **HTML**, **JavaScript** et **Tailwind CSS**, sans framework JavaScript.

### Stack technique

| Élément         | Version / Détail                                      |
|-----------------|-------------------------------------------------------|
| Langage         | HTML et JavaScript (modules ES)                       |
| Framework JS    | Aucun                                                 |
| CSS             | Tailwind CSS 4, classes nommées avec la méthode BEM   |
| Build / Dev     | Vite 8                                                |

### Installation et lancement

```bash
cd front
cp .env.example .env          # à faire une seule fois, puis remplir BACK_URL
npm install                   # installe les dépendances
npm run dev                   # démarre sur http://localhost:5173
```

Le backend doit être lancé pour voir les objets et se connecter. Il crée deux comptes de test : `admin` / `admin` et `client` / `client`.

### Configuration

Le fichier `.env` n'est pas envoyé sur Git. Le modèle à copier est `.env.example`, où la valeur est vide.

| Variable   | Rôle                    | Exemple                 |
|------------|-------------------------|-------------------------|
| `BACK_URL` | L'adresse du backend    | `http://localhost:8080` |

### Pages

| Page           | Adresse           | Accès                 | Contenu                                        |
|----------------|-------------------|-----------------------|------------------------------------------------|
| Catalogue      | `/`               | Tout le monde         | La liste des objets, et l'ajout au panier      |
| Panier         | `/panier.html`    | Tout le monde         | Les quantités, le total et l'envoi de la commande (il faut être connecté) |
| Connexion      | `/connexion.html` | Tout le monde         | Le formulaire de connexion                     |
| Administration | `/admin.html`     | Admins (`ROLE_ADMIN`) | Le formulaire pour ajouter un objet, et la gestion des commandes |

Le menu change selon l'utilisateur : « Se connecter » ou « Se déconnecter », et le lien « Administration » seulement pour un admin. Le lien « Panier » montre le nombre d'objets.

Sur la page Administration, un admin voit toutes les commandes, des plus récentes aux plus anciennes : numéro, client, date, statut et total. Un clic sur une commande ouvre son détail : il peut changer son statut, supprimer une ligne, ou supprimer toute la commande. La dernière ligne d'une commande ne peut pas être supprimée seule : il faut supprimer la commande.

Le panier est gardé dans le navigateur (`localStorage`) : il reste après un rechargement ou une connexion. Il est vidé après une commande ou une déconnexion. Les noms et les prix sont toujours relus depuis le backend.

### Appels à l'API

| Action                        | Appel                     |
|-------------------------------|---------------------------|
| Se connecter                  | `POST /api/auth/login`    |
| Se déconnecter                | `POST /api/auth/logout`   |
| Savoir qui est connecté       | `GET /api/auth/me`        |
| Récupérer le jeton CSRF       | `GET /api/csrf`           |
| Afficher le catalogue         | `GET /api/objet`          |
| Ajouter un objet (admin)      | `POST /api/objet/create`  |
| Envoyer une commande          | `POST /api/commande`      |
| Voir les commandes (admin : toutes) | `GET /api/commande` |
| Changer le statut d'une commande (admin) | `PATCH /api/commande/{id}/update-statut` |
| Supprimer une ligne d'une commande (admin) | `DELETE /api/commande/{id}/ligne/{idLigne}/delete` |
| Supprimer une commande (admin) | `DELETE /api/commande/{id}/delete` |

En développement, Vite envoie les appels `/api` au backend : pour le navigateur, tout vient de `http://localhost:5173`.

### Session et sécurité

- **Session** : le backend garde la session avec un cookie. Les appels se font avec `fetch` et envoient les cookies.
- **CSRF** : le jeton est lu dans le cookie `XSRF-TOKEN`, puis envoyé dans l'en-tête `X-XSRF-TOKEN` pour les appels qui modifient des données. Si le cookie n'existe pas, le jeton est demandé à `/api/csrf`.
- **XSS** : le nom et le prix des objets sont affichés avec `textContent`, jamais avec `innerHTML`.
- **Droits** : le front cache le formulaire d'ajout et les commandes aux non-admins, mais c'est le backend qui bloque vraiment.
- **Retour après connexion** : la page de connexion renvoie seulement vers les pages du site (`/`, `/panier.html`, `/admin.html`), jamais vers un autre site.

| Réponse du backend | Ce que fait le front                                                        |
|--------------------|-----------------------------------------------------------------------------|
| 401 à la connexion | Affiche « Nom d'utilisateur ou mot de passe incorrect »                     |
| 401 ailleurs       | Va à la page de connexion, puis revient sur la page (pour le menu : il affiche « Se connecter ») |
| 403                | Affiche un message de refus                                                 |
| 400 avec des erreurs par champ | Sur le formulaire d'ajout d'un objet : affiche chaque message sous son champ |
| Autre 4xx          | Affiche ce qui a échoué, puis le message du backend (ex. « La commande n'a pas pu être envoyée. Objet introuvable : 3 ») |
| 5xx                | Affiche ce qui a échoué, puis « réessayez plus tard »                       |

### Structure

```
front/
├── index.html             # Page catalogue (accueil)
├── panier.html            # Page panier
├── connexion.html         # Page de connexion
├── admin.html             # Page d'administration
├── .env.example           # Modèle du fichier .env
├── vite.config.js         # Configuration de Vite
├── package.json           # Dépendances et commandes
└── src/
    ├── api/               # Appels au backend
    │   ├── client.js      # Envoi des demandes, jeton CSRF, erreurs
    │   ├── auth.js        # Connexion, déconnexion, utilisateur connecté
    │   ├── objets.js      # Catalogue et ajout d'un objet
    │   └── commandes.js   # Envoi et gestion des commandes
    ├── services/
    │   └── panier.js      # Lit et enregistre le panier dans le navigateur
    ├── composants/
    │   ├── entete.js      # Affiche le bon menu et gère la déconnexion
    │   └── message.js     # Affiche les messages
    ├── outils/
    │   └── format.js      # Écrit les prix en pièces d'or et les dates
    ├── pages/             # Un script par page HTML
    │   ├── catalogue.js   # Affiche les objets et les ajoute au panier
    │   ├── panier.js      # Gère la page panier et envoie la commande
    │   ├── connexion.js   # Gère le formulaire de connexion
    │   └── admin.js       # Gère l'ajout d'un objet et les commandes
    └── styles/
        └── style.css      # Styles Tailwind (BEM)
```

### Commandes utiles

| Commande        | Description                                     |
|-----------------|-------------------------------------------------|
| `npm install`   | Installe les dépendances                        |
| `npm run dev`   | Lance le serveur de développement               |
| `npm run build` | Prépare le site pour la mise en ligne (`dist/`) |
