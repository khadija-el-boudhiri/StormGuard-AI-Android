# CineVerse

CineVerse permet de découvrir des films et des séries, de les noter et de retrouver ses favoris. Ce mini-projet Android réalisé par trois étudiantes associe navigation entre écrans, accès à une API et stockage local.

> Le dépôt a conservé son nom historique `StormGuard-AI-Android` pour préserver le lien communiqué à la professeure. Le projet actuel est **CineVerse**.

## Les huit écrans

| Activité | Fonctionnalités |
| --- | --- |
| `MainActivity` | Parcourir les titres populaires, passer des films aux séries et retrouver en priorité les genres préférés. |
| `SearchActivity` | Rechercher un titre dans la catégorie choisie, ouvrir un résultat ou réessayer après une erreur réseau. |
| `DetailActivity` | Consulter la fiche, partager le titre, ouvrir le formulaire de notation et utiliser ☆ pour ajouter un favori ou ★ pour le retirer. |
| `FavoritesActivity` | Parcourir les favoris par ordre alphabétique, rouvrir une fiche ou confirmer un retrait. |
| `RatingActivity` | Attribuer de 1 à 5 étoiles, saisir un commentaire facultatif et modifier une évaluation existante. |
| `ReviewsActivity` | Consulter les avis du plus récemment modifié au plus ancien, les modifier ou les supprimer. |
| `HistoryActivity` | Retrouver les dernières fiches consultées et supprimer une visite par appui long après confirmation. |
| `PreferencesActivity` | Choisir les films, les séries ou les deux, sélectionner des genres parmi six et réinitialiser les choix. |

## Lancer le projet

**Prérequis** — Git, Android Studio, JDK 17 et plateforme Android SDK 35.

```sh
git clone https://github.com/khadija-el-boudhiri/StormGuard-AI-Android.git CineVerse_Final
cd CineVerse_Final
```

1. Dans Android Studio, ouvrir `CineVerse_Final` via **File → Open**. Le dossier doit contenir `settings.gradle`.
2. Dans **Tools → SDK Manager**, installer Android 15 (API 35). Sous **Settings → Build, Execution, Deployment → Build Tools → Gradle**, choisir le JDK 17.
3. Synchroniser Gradle avec une connexion Internet pour le premier téléchargement des dépendances.
4. Sélectionner `app` et un émulateur ou téléphone Android 7.0 (API 24) ou plus récent, puis cliquer sur **Run ▶**.

### Mode démo ou catalogue TMDB

**Sans clé**, l’application utilise les huit titres fictifs de `Demo.java`. Après compilation, la démo fonctionne hors connexion. Rechercher « Tanger » et noter *Les nuits de Tanger* sans toucher à ☆. Le titre apparaît dans **Avis** et **Historique**, mais pas dans **Favoris**.

**Avec TMDB**, créer `tmdb.properties` à côté de `settings.gradle`. Saisir sa propre clé API v3 après le signe `=`, synchroniser puis recompiler.

```properties
TMDB_API_KEY=
```

Si la même propriété figure dans `local.properties`, elle est prioritaire. Pour revenir en démo, retirer la clé des deux fichiers et recompiler. Git ignore ces fichiers, mais la compilation intègre la clé à l’APK connecté. **Distribuer uniquement un APK compilé sans clé.**

### Compiler à la racine du projet

| Système | Compilation et analyse lint |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat :app:assembleDebug :app:lintDebug` |
| Linux ou macOS | `./gradlew :app:assembleDebug :app:lintDebug` |

L’APK se trouve dans `app/build/outputs/apk/debug/app-debug.apk` et le rapport dans `app/build/reports/lint-results-debug.html`.

## Architecture commune

Le module `app` regroupe les écrans XML dans `app/src/main/res/layout` et les classes Java dans cinq packages.

```text
app/src/main/java/com/example/cineverse/
├── activities/  8 activités, Team, MediaContract, LibraryMedia
├── adapters/    MediaAdapter, FavoriteAdapter, ReviewAdapter
├── models/      MediaItem, Favorite, Review, PreferencesData
├── database/    AppDatabase, FavoriteDao, ReviewDao, HistoryDbHelper, DbWorker
└── network/     MovieApi, Demo, NetworkReceiver, NetworkUtils
```

```mermaid
flowchart TD
    A[Activités Java et vues XML] --> B[Adaptateurs et listes]
    A --> C[MovieApi]
    C --> D[Catalogue de démonstration]
    C --> E[TMDB via Volley]
    A --> F[DbWorker]
    F --> G[Room et DAO]
    F --> H[HistoryDbHelper]
    G --> I[(Favoris et avis)]
    H --> J[(Historique et préférences)]
```

### Stockage local

Les deux bases SQLite sont **créées automatiquement sur l’appareil** au premier accès. **Aucun serveur MySQL ni script d’initialisation n’est nécessaire.** La démo utilise des fichiers distincts, `demo_library.db` et `demo_history.db`, pour séparer ses données de celles du catalogue réel.

| Base en mode connecté | Tables et responsabilités |
| --- | --- |
| `library.db` · Room | `favorites` contient les titres ajoutés volontairement. `reviews` conserve la note, le commentaire et la date de modification. Chaque table possède son propre DAO et une clé composée de `type` et `id`. |
| `history.db` · SQLiteOpenHelper | `history` enregistre la dernière visite après le chargement réussi d’une fiche. Une nouvelle visite actualise la même ligne. `preferences` conserve le type de contenu et les genres choisis. |

L’objectif pédagogique est de comparer les entités et DAO de Room aux requêtes SQL écrites à la main avec `SQLiteOpenHelper`, `ContentValues` et `Cursor`.

**Favoris et avis sont indépendants.** Seule l’action ☆ de la fiche déclenche l’ajout via `Team.setFavorite()` et `FavoriteDao`. `RatingActivity` écrit uniquement via `ReviewDao`. Chaque liste lit sa table et toute suppression laisse l’autre intacte.

## Technologies et notions du cours

| Composant | Version déclarée |
| --- | --- |
| Application | 1.0 · code 1 |
| Java et interfaces | Java 17 · XML |
| SDK Android | Minimum 24 · cible 34 · compilation 35 |
| Outils de compilation | Gradle 8.9 · Android Gradle Plugin 8.7.3 |
| Bibliothèques AndroidX | AppCompat 1.6.1 · ConstraintLayout 2.1.4 · Room 2.6.1 |
| Réseau | Volley 1.2.1 · API TMDB v3 |

| Notion étudiée | Application dans CineVerse |
| --- | --- |
| `Activity`, `Intent`, cycle de vie | Transmettre `media_id` et `media_type`, puis actualiser la fiche dans `onResume()`. |
| `ListView`, `ArrayAdapter`, `SimpleCursorAdapter` | Afficher des objets Java dans les listes et les lignes SQLite dans l’historique. |
| `RatingBar`, `AlertDialog`, `Bundle` | Saisir une note, confirmer une suppression et préserver un brouillon à la rotation. |
| Volley et JSON | Charger le catalogue, interpréter les réponses et télécharger les affiches. |
| Room, DAO, SQLite et `ContentValues` | Insérer, lire, modifier et supprimer les données locales. |
| Thread secondaire et interface | Exécuter les accès aux bases avec `DbWorker.EXECUTOR`, puis actualiser les vues sur le thread principal. |

## Répartition du travail

| Contribution | Responsabilités |
| --- | --- |
| Étudiante 1 · P1 | Accueil, fiche détaillée, intégration TMDB, mode démo et gestion de la connexion. |
| Étudiante 2 · P2 | Favoris, saisie et consultation des évaluations, entités Room et DAO. |
| Étudiante 3 · P3 | Recherche, historique, préférences et gestion de SQLite avec `HistoryDbHelper`. |

## Tests et limites

- **Compilation sans clé** — `assembleDebug` et `lintDebug` réussis, 0 erreur et 73 avertissements lint.
- **Sur émulateur** — Navigation dans les huit écrans, recherche, réinitialisation des préférences et migrations des deux bases de v1 à v2 avec des données de test.
- **Indépendance vérifiée dans Room** — Sur un titre sans favori ni avis, passer de 4/5 à 5/5 a laissé un seul avis et zéro favori. Après ajout volontaire, retirer le favori a conservé la note. Après nouvel ajout, supprimer l’avis a conservé le favori, y compris après redémarrage.
- **Réseau** — La recherche TMDB a abouti après reconnexion et nouvel essai. Si une affiche ne se télécharge pas, l’image de remplacement peut rester visible.

This product uses the TMDB API but is not endorsed or certified by TMDB.
