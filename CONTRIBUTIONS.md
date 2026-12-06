# Note de contribution

Ce document résume la contribution de chaque membre du binôme au projet. Il s'appuie sur l'historique Git de la branche distante `origin/master`, hors commits de merge, et sur les titres des commits.

| Membre | Commits | Période | Lignes ajoutées / supprimées |
|---|---|---|---|
| Axel Charrier | 32 | 02/11/2026 → 03/12/2026 | +3 109 / −171 |
| Jordy Alec NTWARI | 19 | 25/11/2026 → 05/12/2026 | +3 887 / −553 |

> Les commits d'Axel apparaissent sous deux noms d'auteur : `axel` et `axelcharrier`.

---

## 1. Axel Charrier : back-end, sécurité, conteneurisation et CI

Axel a surtout travaillé sur l'API back-end : architecture, modèle de données, sécurité et règles métier. Il a aussi mis en place l'infrastructure (Docker, CI) et les tests unitaires.

### Initialisation du projet
- Initialisation du back-end (`init-back`).
- Ajout du `.env` au `.gitignore` et mise à jour des versions des dépendances.
- Mises à jour successives du README.

### Architecture en couches du back-end
- **Domain** : création des entités de l'application.
- **Repository** : création des repositories pour chaque entité.
- **DTO** : création des DTO de sortie, puis des DTO d'entrée. Un DTO a été corrigé pour éviter une boucle infinie lors du mapping.
- **Service** : création des services et de leurs interfaces.
- **Web** : création des contrôleurs et affichage systématique des erreurs.

### Fonctionnalités de l'API
- Endpoint de modification du statut d'une commande.
- Ajout des utilisateurs et liaison entre utilisateur et commande.
- Endpoint de logout.
- Refonte des endpoints : utilisation de `@PathVariable`, suppression du `getAll` au profit d'une recherche par id, suppression des méthodes inutilisées (`findByCommande`, etc.).
- Correction et application des règles métier.

### Sécurité
- Configuration CSRF et endpoint de récupération du token CSRF.
- Gestion des droits sur les endpoints : rôle admin requis pour supprimer une ligne de commande, et ajustement des règles de rôle.

### Outils, infrastructure et qualité
- Intégration d'OpenAPI et de Scalar pour documenter et tester l'API.
- Création des Dockerfiles et du `docker-compose`.
- Création des tests unitaires.
- Création de la pipeline CI, ajustements, puis retrait de l'étape *dependency graph*.
- Nettoyage du `.env.example` (retrait de la valeur `BACK_URL`).

---

## 2. Jordy Alec NTWARI : front-end, validation et gestion des erreurs

Jordy a surtout travaillé sur le front-end : pages, panier et administration. Il a aussi renforcé la validation des données et la gestion des erreurs côté API.

### Conventions et documentation
- Ajout des conventions de commit (*Conventional Commits*).
- README complété pour la partie front, l'affichage des erreurs et la nouvelle arborescence du front.

### Front-end
- Pages de connexion et de catalogue.
- Page d'administration, configuration `.env` du front et catalogue public.
- Panier et passage de commande côté front.
- Gestion des commandes depuis la page d'administration.
- Affichage des erreurs sous les champs du formulaire d'ajout (#24).
- Réorganisation du front en couches, puis mise à jour des fichiers concernés.
- Ajout d'un pied de page sur toutes les pages.

### Back-end : données, validation et erreurs
- Ajout d'objets de départ dans le catalogue (jeu de données initial).
- Contraintes de validation sur les DTO de commande (#20).
- Nom et prix obligatoires dans `ObjetCreationDto` (#21).
- Gestionnaire d'erreurs commun et exceptions dédiées (#22).
- Erreurs par champ et message dédié pour chaque appel à l'API (#24).
- Tests de la validation et des erreurs de l'API.

### CI
- Retrait de l'étape *dependency graph* de la CI.

### Tickets et pull requests (front)

| Contribution | Ticket | PR |
|---|---|---|
| Pages de connexion, de catalogue et d'ajout d'un objet | #4 | #10 |
| Panier et passage de commande | #4 | #17, #19 |
| Gestion des commandes sur la page d'administration | — | #23 |
| Affichage des erreurs de l'API | #5, #24 | #27 |
| Réorganisation du front en couches | #30 | #28 |
| Pied de page | #31 | #29 |

### Choix techniques (front)
- **Vite** : les appels `/api` passent par Vite, puis par nginx en production. Pour le navigateur, le front et l'API sont à la même adresse : le cookie de session et le jeton CSRF fonctionnent sans réglage en plus.
- **Tailwind avec des classes BEM** : le CSS s'écrit plus vite, avec des noms de classes clairs.
- **Connexion** : le front envoie le nom et le mot de passe au back, puis lui demande qui est connecté pour afficher le bon menu. La page d'administration est cachée aux autres utilisateurs, mais c'est le back qui bloque vraiment.
- **Jeton CSRF** : le front lit le jeton dans le cookie déposé par le back et le renvoie à chaque requête qui modifie une donnée.
- **Validation** : c'est le back qui vérifie les données. Le front affiche ses messages, sous le bon champ quand c'est possible.
- **Affichage** : les noms des objets sont écrits comme du texte (`textContent`), jamais comme du HTML, pour qu'un nom piégé ne puisse pas lancer de code.
- **Panier** : il est gardé dans le navigateur pour rester après un rechargement. Les noms et les prix sont toujours relus depuis le back.
- **Organisation du code** : le front est rangé par rôle : appels au back, panier, éléments communs, outils, et un fichier par page.

### Difficultés et solutions (front)
- Le jeton CSRF n'existait pas encore au premier appel : le front le demande d'abord au back, puis envoie la requête.
- Le back changeait un prix de 1,5 en 1 sans prévenir : le formulaire vérifie que le prix est un nombre entier.
- Un objet du panier pouvait avoir été supprimé du catalogue : le front le retire du panier et prévient l'utilisateur.

---

## Synthèse

| Domaine | Axel Charrier | Jordy Alec NTWARI |
|---|---|---|
| Architecture back-end (domain, repository, service, contrôleurs) | ✅ | |
| Endpoints métier et règles métier | ✅ | |
| Sécurité (CSRF, rôles, logout) | ✅ | |
| Validation des DTO et gestion centralisée des erreurs | | ✅ |
| Front-end (pages, panier, administration) | | ✅ |
| Docker / docker-compose | ✅ | |
| Pipeline CI | ✅ | ✅ |
| Tests | ✅ (tests unitaires) | ✅ (validation et erreurs API) |
| Documentation (README, conventions) | ✅ | ✅ |
