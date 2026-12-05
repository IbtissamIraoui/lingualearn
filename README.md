<p align="center">
  <img src="docs/logo/lingo-logo.svg" alt="Logo Lingo" width="120">
</p>

<h1 align="center">Lingo</h1>

<p align="center">
  Application Android pour apprendre une langue en quelques minutes par jour, avec un tuteur IA.
</p>

## Fonctionnalités

- **Parcours** : 5 étapes à débloquer, série de jours (🔥) et points d'expérience (⚡).
- **Quiz** : questions générées par l'IA dans 6 langues (anglais, français, espagnol, arabe, japonais, allemand), avec chronomètre et niveau calculé selon le score.
- **Tuteur IA** : conversation avec 4 personnalités (professeur bienveillant, examinateur strict, ami d'échange, guide touristique), lecture vocale des réponses et dictée au micro.
- **Scanner** : reconnaissance de texte avec la caméra (ML Kit).
- **Profil** : statistiques par langue, meilleur score et déconnexion.

## Technologies

- Java, Material 3 (thème clair et sombre), ViewBinding
- Room (scores et historique du chat), LiveData et ViewModel
- Retrofit, Gson et OkHttp pour l'API Ollama
- Firebase Authentication, Firestore et Crashlytics
- CameraX, ML Kit, Lottie

## Prérequis

- Android Studio récent, JDK 17
- Android 7.0 (API 24) ou plus ; compilé avec l'API 36
- Un projet Firebase : placez votre fichier `google-services.json` dans `app/`
- Un serveur [Ollama](https://ollama.com) joignable depuis l'appareil

## Configuration du serveur IA

L'adresse et le modèle d'Ollama se règlent dans `gradle.properties` (ou en ligne de commande) :

```properties
ollama.baseUrl=http://192.168.1.10:11434/
ollama.model=llama3.2:1b
```

```powershell
./gradlew.bat :app:installDebug -Pollama.baseUrl=http://192.168.1.10:11434/
```

Par défaut, les connexions non chiffrées (HTTP) ne sont autorisées que vers l'adresse déclarée dans
`app/src/main/res/xml/network_security_config.xml`. Si vous changez de serveur, mettez ce fichier à jour,
ou utilisez HTTPS.

## Lancer l'application

```powershell
./gradlew.bat :app:installDebug
```

## Tests

```powershell
./gradlew.bat :app:testDebugUnitTest
```

Les tests couvrent l'analyse des questions générées (`QuizParser`), les niveaux (`QuizLevel`) et le calcul de la série (`StreakCalculator`).

## Structure

```
app/src/main/java/com/example/lingualearn/
├── quiz/          Modèle de question, analyse de la réponse IA, niveaux, série
├── repository/    Accès aux données (Ollama, quiz, chat)
├── viewmodel/     Écrans : quiz, tuteur IA
├── data/local/    Base Room
└── *Fragment.java Écrans (Accueil, Quiz, Tuteur IA, Scanner, Profil, Connexion)
docs/logo/         Logo au format SVG
```

## Maquette

La maquette Figma des écrans est disponible ici : https://www.figma.com/design/LR6qiBbtWaWUO21BuSmkaE
