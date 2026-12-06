# StormGuard AI — Application Android de Prévisions et d'Alertes Météorologiques Extrêmes

> **Projet Universitaire — Module Développement Mobile Android (Java / XML)**  
> **Réalisé par :** Khadija El Boudhiri  
> **Filière :** Intelligence Artificielle et Data Science (EMSI — 4ème année)

---

## 1. Présentation et Objectifs du Projet

**StormGuard AI** est une application Android native conçue pour la visualisation, le suivi et l'analyse intelligente des événements météorologiques extrêmes (orages violents, tornades, inondations éclair, tempêtes hivernales).

L'objectif de cette version est de fournir une solution Android **autonome, fluide, professionnelle et esthétique** (Design Glassmorphism avec arrière-plan atmosphérique d'orage), intégrant les concepts fondamentaux du développement mobile natif sans dépendance externe à un backend ou à une API en ligne pour cette phase initiale.

---

## 2. Architecture des Activités (Screens)

L'application est articulée autour de quatre Activités principales :

### 1. Official Weather Alerts (`WeatherAlertsActivity`)
- **Alerte Critique Principale** : Présentation mise en valeur (Carte Glassmorphic translucide à ~40% d'opacité avec bordure lumineuse orange/rouge) pour les événements de niveau *Severe* ou *Extreme*.
- **Historique et Alertes Secondaires** : Liste défilante via `RecyclerView` (cartes pour les niveaux *Moderate* et *Minor*).
- **Actions Contextuelles** : Menus `PopupMenu` attachés à chaque carte pour marquer comme lue, afficher les détails ou ouvrir l'Assistant IA.
- **Barre d'outils** : Menu à trois points donnant accès au profil utilisateur et au déclenchement de notifications de démonstration.

### 2. Alert Details (`AlertDetailsActivity`)
- **Fiche Détaillée** : Description complète du phénomène, localisation, période de validité et niveau de gravité.
- **Timeline de Prévisions 6 Heures** : `RecyclerView` horizontale affichant l'évolution de la tempête (avec mise en valeur du pic de risque à 16:00).
- **Consignes de Sécurité** : Liste dynamique des précautions d'urgence et boîtes de dialogue de confirmation (`AlertDialog`).

### 3. AI Weather Assistant (`AiAssistantActivity`)
- **Chatbot Conversational** : Interface de discussion professionnelle adaptative avec gestion de 3 types de bulles (`ChatAdapter` multi-ViewTypes : Bannière d'alerte suivie, messages utilisateur, messages assistant).
- **Chips de Suggestions** : Accès rapide aux questions fréquentes (*"Prévisions 6 h"*, *"Comprendre l'alerte"*).
- **Moteur de Simulation (`AiAssistantService`)** : Génération de réponses contextuelles simulées en fonction de l'alerte active et des mots-clés de la question.

### 4. Profil Utilisateur (`ProfileActivity`)
- Consultation et modification des informations de l'utilisateur (*Nom, Prénom, État, Ville*).
- Gestion des préférences de notifications sauvegardées localement.

---

## 3. Technologies et Concepts du Cours Appliqués

| Notions du Cours / AndroidX | Utilisation & Justification dans StormGuard AI |
|---|---|
| **Langage & Formats** | **Java 11** pour la logique métier et **XML** pour la structure déclarative des vues UI. |
| **Composants d'Interface** | `ConstraintLayout`, `RelativeLayout`, `LinearLayout`, `CardView`, `FrameLayout` et `NestedScrollView`. |
| **Navigation & Intents** | Transit inter-activities via `Intent` explicites et passage d'identifiants avec `putExtra("EXTRA_ALERT_ID", id)`. |
| **Listes Performantes** | `RecyclerView`, `Adapter` et `ViewHolder` personnalisés pour le recyclage mémoire et la gestion de layouts multiples. |
| **Menus Dynamiques** | `PopupMenu` pour les actions rapides par carte et menus d'options supérieurs. |
| **Dialogues & Notifications** | `AlertDialog` pour les confirmations utilisateur, et `NotificationChannel` / `PendingIntent` pour les alertes système. |
| **Persistance Locale** | `SharedPreferences` via `PreferencesManager` pour conserver l'état de lecture des alertes et le profil utilisateur. |
| **Patron de Conception** | **Repository Pattern (`MockWeatherRepository`)** pour centraliser les données simulées et isoler l'accès aux données. |

---

## 4. Organisation des Fichiers et du Code

```
com.example.meteo_projet
│
├── activities
│   ├── WeatherAlertsActivity.java    // Centre d'alertes principal (Activity 1)
│   ├── AlertDetailsActivity.java     // Détails de l'alerte & timeline (Activity 2)
│   ├── AiAssistantActivity.java      // Assistant météo conversationnel (Activity 3)
│   └── ProfileActivity.java          // Gestion du profil et réglages (Activity 4)
│
├── adapters
│   ├── WeatherAlertAdapter.java      // Adapter RecyclerView pour les alertes normales
│   ├── HourlyForecastAdapter.java    // Adapter RecyclerView horizontal (Prévisions 6h)
│   └── ChatAdapter.java              // Adapter RecyclerView multi-types (Chatbot)
│
├── models
│   ├── SeverityLevel.java            // Enumération des niveaux de gravité et styles associés
│   ├── WeatherAlert.java             // Modèle de données d'une alerte météo
│   ├── HourlyForecast.java           // Modèle de prévision horaire
│   └── ChatMessage.java              // Modèle de message de discussion
│
├── data
│   ├── MockWeatherRepository.java    // Source unique centralisée des données météo simulées
│   └── PreferencesManager.java       // Wrapper SharedPreferences pour la persistance locale
│
└── services
    ├── AiAssistantService.java       // Moteur simulé de réponses adaptatives pour l'assistant
    └── NotificationHelper.java       // Helper pour la création des NotificationChannels et notifications
```

---

## 5. Instructions d'Installation et d'Exécution

### Prérequis
- **Android Studio** (Version 2023.1+ recommandée).
- **JDK 11** configuré.
- **Android SDK** API level 24 (Android 7.0) minimum, API 34+ cible.
- Émulateur Android (ex: Pixel 7 API 34) ou appareil physique connecté.

### Étapes
1. Cloner le dépôt Git :
   ```bash
   git clone https://github.com/votre-compte/stormguard-ai.git
   ```
2. Ouvrir le projet dans **Android Studio**.
3. Laisser Gradle synchroniser les dépendances (`Sync Project with Gradle Files`).
4. Lancer l'application sur l'émulateur ou l'appareil via le bouton **Run** (`Shift + F10`).

---

## 6. Limites Actuelles et Perspectives d'Évolution

### Limites Actuelles (Phase 1 — Prototype Démo)
- **Données Simulées** : Les alertes et prévisions sur 6h sont générées localement par `MockWeatherRepository`.
- **Assistant Simulé** : L'assistant utilise des règles d'intention et des mots-clés localement au lieu d'une API LLM distante.
- **Fonctionnement Hors Ligne** : L'application fonctionne à 100% hors ligne sans serveur distant.

### Perspectives Futures (Phase 2 — Intégration Backend)
- **API Météo Officielle** : Connexion aux flux de données en temps réel de la NWS (*National Weather Service* des États-Unis).
- **Backend StormGuard AI** : Intégration d'une API REST avec Retrofit pour récupérer dynamiquement les alertes.
- **Machine Learning & NLP** : Intégration du véritable modèle d'intelligence artificielle et du modèle de langage pour l'assistant conversationnel.

---

## 7. Auteurs

- **Khadija El Boudhiri**
- **Fatima Ezzahra Moujib**
- **Soukaina Hasbi**

Élèves ingénieures en Intelligence Artificielle et Data Science (EMSI).

Projet réalisé en équipe dans le cadre du module de Développement Mobile Android.
