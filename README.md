<p align="center">
  <img src="docs/logo/lingo-logo.svg" alt="Logo Lingo" width="120">
</p>

<h1 align="center">Lingo</h1>

<p align="center">
  Application Android pour apprendre une langue en quelques minutes par jour, avec un tuteur IA.
</p>

<p align="center">
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-0E7C86">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-0A5A62">
  <img alt="Material 3" src="https://img.shields.io/badge/Material-3-F2B705">
</p>

## Aperçu

<p align="center">
  <img src="docs/screenshots/accueil.png" alt="Accueil : parcours en 5 étapes" width="23%">
  <img src="docs/screenshots/quiz.png" alt="Quiz : choix de la langue" width="23%">
  <img src="docs/screenshots/tuteur.png" alt="Tuteur IA" width="23%">
  <img src="docs/screenshots/profil.png" alt="Profil : progression" width="23%">
</p>

<p align="center">
  <sub>Accueil · Quiz · Tuteur IA · Profil</sub>
</p>

## Fonctionnalités

| Écran | Ce qu'il fait |
|---|---|
| **Accueil** | Parcours de 5 étapes à débloquer, série de jours (🔥) et points d'expérience (⚡). |
| **Quiz** | Questions générées par l'IA en anglais, français, espagnol, arabe, japonais et allemand. Chronomètre, 5 questions, niveau calculé selon le score. |
| **Tuteur IA** | Conversation avec 4 personnalités (professeur bienveillant, examinateur strict, ami d'échange, guide touristique). Lecture vocale des réponses et dictée au micro. L'historique est conservé. |
| **Scanner** | Reconnaissance de texte avec la caméra (ML Kit). |
| **Profil** | Nombre de quiz, meilleur score, résultat par langue, déconnexion. |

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

Si le serveur est injoignable, le quiz affiche un message d'erreur et le tuteur indique qu'il ne peut pas répondre.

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
docs/screenshots/  Captures d'écran
```

## Maquette

La maquette Figma des écrans est disponible ici : https://www.figma.com/design/LR6qiBbtWaWUO21BuSmkaE
