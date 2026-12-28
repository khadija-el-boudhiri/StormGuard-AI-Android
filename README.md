# CineVerse

CineVerse est une application Android de découverte de films et de séries. Ce mini-projet universitaire, réalisé par trois étudiantes, associe la recherche de titres à une bibliothèque personnelle enregistrée sur l’appareil.

Le nom du dépôt, `StormGuard-AI-Android`, vient du projet précédent. Nous l’avons conservé pour garder le lien déjà communiqué à notre professeure. Le projet actuel est **CineVerse**.

## Fonctionnalités

- Parcourir les films et les séries populaires, puis rechercher un titre par catégorie.
- Consulter une fiche avec son affiche, son synopsis et sa note, puis la partager.
- Sur une fiche, toucher ☆ pour ajouter un favori ou ★ pour le retirer. Enregistrer une évaluation laisse les favoris inchangés.
- Donner une note de 1 à 5 étoiles, ajouter un commentaire, modifier ou supprimer son avis.
- Retrouver les fiches consultées et supprimer une visite par appui long, sans perdre ses favoris ni ses avis.
- Choisir un type de contenu et des genres à privilégier sur l’accueil, puis réinitialiser ses préférences.

## Exécution dans Android Studio

1. Dans Android Studio, choisir **File → Open** et ouvrir le dossier qui contient `settings.gradle`. Si le dépôt affiche encore StormGuard AI, sélectionner la branche `final-cineverse` avant la synchronisation.
2. Installer la plateforme Android SDK 35 et sélectionner le JDK 17 pour Gradle.
3. Laisser Android Studio synchroniser le projet avec le wrapper Gradle 8.9 fourni. La première synchronisation peut nécessiter une connexion Internet.
4. Sélectionner le module `app` et lancer **Run** sur un émulateur ou un appareil sous Android 7.0 (API 24) ou plus récent.

### Mode démo

Sans clé API, CineVerse utilise des titres fictifs et fonctionne hors connexion. Pour un premier essai, rechercher « Tanger » dans les films, ouvrir la fiche, ajouter le titre aux favoris et le noter. Les listes Favoris, Avis et Historique permettent de retrouver ces données.

### Mode connecté

Pour consulter le catalogue de [TMDB](https://www.themoviedb.org/), créer un fichier `tmdb.properties` à la racine, à côté de `settings.gradle`. Y ajouter une ligne `TMDB_API_KEY=` suivie de sa propre clé API v3, puis recompiler. Git ignore ce fichier. La compilation intègre la clé dans l’APK connecté. Pour distribuer un APK de démonstration, compiler sans clé. Les données locales de démonstration et celles du catalogue TMDB sont séparées.

## Architecture et concepts Android

Le projet contient un module `app` et huit activités Java. Les écrans sont définis en XML dans `app/src/main/res/layout`. Les classes sont regroupées sous `app/src/main/java/com/example/cineverse`.

| Package | Responsabilité |
| --- | --- |
| `activities` | Écrans, navigation par Intent, dialogues de confirmation et raccords entre écrans |
| `adapters` | Affichage des titres, favoris et avis dans des ListView avec ArrayAdapter |
| `models` | Données des médias, des favoris, des avis et des préférences |
| `database` | Room 2.6.1 et DAO pour les favoris et avis, SQLiteOpenHelper pour l’historique et les préférences |
| `network` | Requêtes Volley, chargement des affiches, suivi de la connexion et catalogue de démonstration |

Les accès aux bases sont exécutés sur un thread secondaire partagé. L’historique utilise un Cursor et un SimpleCursorAdapter. Une visite est enregistrée après le chargement réussi de la fiche. Le type et l’identifiant distinguent un film et une série qui portent le même numéro.

## Compilation et vérifications

Depuis la racine du projet, sous Windows avec PowerShell

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

Sous Linux ou macOS

```sh
./gradlew :app:assembleDebug :app:lintDebug
```

Gradle génère l’APK dans `app/build/outputs/apk/debug/app-debug.apk` et le rapport lint dans `app/build/reports/lint-results-debug.html`.

## Crédits

This product uses the TMDB API but is not endorsed or certified by TMDB.
