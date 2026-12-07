# BiblioJDBCL3 – Gestion des livres (Licence 3)

Application Java **en mode console** qui gère le fonds de livres d'une bibliothèque universitaire et les emprunts des étudiants. Toute la persistance passe par **JDBC pur** (`java.sql.*`), sans ORM.

Projet réalisé dans le cadre du cours de Java de la Licence 3 Génie Logiciel, ISI Dakar.

## Fonctionnalités

Le menu principal propose six modules :

| Module | Fonctionnalités |
|---|---|
| **Catégories** | Ajouter, modifier, supprimer, lister avec le nombre de livres de chacune |
| **Auteurs** | CRUD complet, recherche par nom (partielle, insensible à la casse), livres d'un auteur |
| **Livres** | CRUD, détail (auteur, catégorie, exemplaires disponibles / total), recherche par titre, ISBN, auteur ou catégorie |
| **Étudiants** | CRUD, recherche par matricule ou par nom, historique des emprunts |
| **Emprunts** | Enregistrer un emprunt, enregistrer un retour, lister les emprunts en cours et en retard (avec le nombre de jours de retard) |
| **Statistiques** | 5 livres les plus empruntés, emprunts par catégorie, 5 étudiants les plus actifs, taux d'occupation du fonds |

### Règles métier

- Un emprunt dure **14 jours** (date de retour prévue = date d'emprunt + 14 jours).
- Avant un emprunt : au moins **un exemplaire disponible**, l'étudiant a **moins de 3 emprunts en cours** et **aucun emprunt en retard**.
- L'emprunt et la décrémentation du stock se font dans **une seule transaction** (`commit` / `rollback`). Il en va de même pour le retour et la réincrémentation du stock.
- Une **pénalité de 100 FCFA par jour de retard** est calculée au moment du retour.
- Suppressions refusées avec un message clair : une catégorie ou un auteur qui a encore des livres, un livre qui a des emprunts (en cours ou dans l'historique), un étudiant qui a des emprunts.
- Unicité vérifiée avant l'enregistrement : libellé d'une catégorie, ISBN d'un livre, matricule et email d'un étudiant.
- Les statistiques sont calculées **en SQL** (`GROUP BY`, `COUNT`, `JOIN`), pas en Java.

## Prérequis

- **JDK 17 ou supérieur** (développé avec Temurin 25)
- **Maven 3.8 ou supérieur**
- Un SGBD, au choix :
    - **MySQL 8+**, ou
    - **PostgreSQL 15+**, ou
    - **Docker** (la base est alors créée et remplie automatiquement)

## Installation

### 1. Récupérer le projet

```bash
git clone <url-du-depot>
cd <dossier-du-projet>
```

### 2. Créer la base de données

Les scripts sont dans le dossier `sql/` :

| Fichier | Rôle |
|---|---|
| `schema-mysql.sql` | Création des tables (MySQL) |
| `schema-postgres.sql` | Création des tables (PostgreSQL) |
| `data.sql` | Jeu de données d'exemple : 5 catégories, 10 auteurs, 30 livres, 15 étudiants, 20 emprunts |

Le schéma doit être exécuté **avant** `data.sql`, sur une base vide.

**Option A : Docker** (la plus simple, schéma et données chargés au premier démarrage)

```bash
docker compose up -d mysql        # ou : docker compose up -d postgres
```

La base `biblio_l3` est créée avec l'utilisateur `biblio` et le mot de passe `biblio`. Pour repartir d'une base vide : `docker compose down -v`.

**Option B : MySQL installé localement**

```bash
mysql -u root -p -e "CREATE DATABASE biblio_l3 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
mysql -u root -p biblio_l3 -e "source sql/schema-mysql.sql"
mysql -u root -p biblio_l3 -e "source sql/data.sql"
```

(Avec XAMPP ou WAMP, `root` n'a généralement pas de mot de passe : retirer l'option `-p`. On peut aussi créer la base et importer les deux fichiers depuis phpMyAdmin.)

**Option C : PostgreSQL installé localement**

```bash
createdb -U <utilisateur> biblio_l3
psql -U <utilisateur> -d biblio_l3 -f sql/schema-postgres.sql
psql -U <utilisateur> -d biblio_l3 -f sql/data.sql
```

> Les dates des emprunts de `data.sql` sont fixes : le nombre d'emprunts « en retard » affiché par l'application dépend donc de la date du jour.

### 3. Configurer la connexion

Les paramètres de connexion ne sont jamais écrits dans le code : ils sont lus dans `src/main/resources/db.properties`. Ce fichier est **ignoré par Git** (il contient un mot de passe). Un modèle est fourni :

```bash
# macOS / Linux
cp src/main/resources/db.properties.example src/main/resources/db.properties

# Windows (PowerShell)
copy src\main\resources\db.properties.example src\main\resources\db.properties
```

Puis ouvrir `db.properties` et renseigner ses valeurs, par exemple :

```properties
# MySQL
db.url=jdbc:mysql://localhost:3306/biblio_l3
db.user=biblio
db.password=biblio

# PostgreSQL (à la place des trois lignes ci-dessus)
# db.url=jdbc:postgresql://localhost:5432/biblio_l3
```

Avec Docker, utiliser `biblio` / `biblio`. Avec un MySQL local sous XAMPP, utiliser `root` et un mot de passe vide. Seul ce fichier change d'un SGBD à l'autre : le code Java reste identique.

## Lancement

Depuis la racine du projet :

```bash
mvn -q compile exec:java
```

Le menu principal s'affiche dans la console. Pour vérifier que le projet compile :

```bash
mvn clean package
```

Le projet peut aussi être ouvert dans IntelliJ IDEA (*Open* sur le dossier, qui contient un `pom.xml`) puis lancé en exécutant la classe `sn.isi.biblio.Main`.

> Sous Windows, si les accents s'affichent mal dans la console, exécuter `chcp 65001` avant de lancer l'application.

## Aperçu

```
=== MENU PRINCIPAL ===
1. Catégories
2. Auteurs
3. Livres
4. Étudiants
5. Emprunts
6. Statistiques
0. Quitter
```

## Architecture

Le code suit quatre couches. Chaque couche n'appelle que celle du dessous : **présentation → service → DAO → base de données**. Aucune requête SQL n'apparaît en dehors de la couche DAO.

```
biblio-jdbc-l3/
├── pom.xml
├── README.md
├── docker-compose.yml
├── sql/
│   ├── schema-mysql.sql
│   ├── schema-postgres.sql
│   └── data.sql
└── src/main/
    ├── java/sn/isi/biblio/
    │   ├── Main.java
    │   ├── config/      DatabaseConnection (lecture de db.properties, connexions)
    │   ├── model/       Category, Author, Book, Student, Loan, StatEntry
    │   ├── dao/         interfaces + implémentations JDBC (une par entité), StatsDao
    │   ├── service/     règles métier, validation des saisies, transactions
    │   ├── ui/          menus console (Scanner) et affichage
    │   └── exception/   DaoException, BusinessRuleException
    └── resources/
        ├── db.properties            (local, ignoré par Git)
        └── db.properties.example
```

## Choix techniques

- **Requêtes paramétrées uniquement** : toute saisie passe par `PreparedStatement` et ses `setXxx()`, sans concaténation de chaînes dans le SQL (protection contre l'injection SQL).
- **Fermeture des ressources** : `Connection`, `PreparedStatement` et `ResultSet` sont fermés avec `try-with-resources`.
- **Connexion centralisée** : une seule classe, `DatabaseConnection`, lit `db.properties` et fournit les connexions via `DriverManager`.
- **Clés générées** : après un `INSERT`, l'identifiant est récupéré avec `Statement.RETURN_GENERATED_KEYS`.
- **Transactions** : emprunt et retour utilisent `setAutoCommit(false)`, `commit()` et `rollback()`. La même `Connection` est passée aux deux DAO concernés, ce qui les place dans la même transaction. La décrémentation du stock est gardée (`available_copies > 0`) pour rester sûre même avec plusieurs utilisateurs.
- **Exceptions** : les `SQLException` sont capturées dans les DAO et relancées en `DaoException` (non vérifiée). Les règles métier lèvent une `BusinessRuleException`. La couche UI affiche des messages lisibles, jamais une pile d'appels.
- **Jointures** : le détail d'un livre (auteur + catégorie) est lu en une seule requête avec `JOIN`.
- **Mapping** : une méthode privée `mapRow(ResultSet)` par DAO transforme une ligne en objet métier.
- **Portabilité** : le même code fonctionne avec MySQL et PostgreSQL, seul `db.properties` change.

## Limites connues

- La pagination des listes de livres (fonctionnalité facultative) n'est pas implémentée.

## Auteur

Demba Bomou – Licence 3 Génie Logiciel, Institut Supérieur d'Informatique (ISI), Dakar.