# 📚 JNotes - Application de gestion de notes

Application Android moderne développée avec **Kotlin** et **Jetpack Compose** pour gérer facilement vos notes et matières.

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-purple.svg)
![Android](https://img.shields.io/badge/Android-API%2024+-green.svg)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.09.00-blue.svg)
![License](https://img.shields.io/badge/License-MIT-blue.svg)

---

## 📱 Fonctionnalités

- 📚 **Gestion des matières** : Ajoutez, modifiez et supprimez des matières
- 📝 **Saisie des notes** : Notes de 0 à 20 avec validation automatique
- 📊 **Catégories personnalisables** : Organisez vos matières par catégorie
- 📈 **Calcul automatique** : 
  - Moyenne générale
  - Moyenne par catégorie
  - Total des points par catégorie
- 🎨 **Interface moderne** : Design Material 3 avec thème personnalisé
- 💾 **Sauvegarde locale** : Données persistantes avec DataStore
- 🔄 **Rafraîchissement** : Rechargez les données en un clic

---

## 📸 Captures d'écran

### Navigation dans l'application

| Écran | Description |
|-------|-------------|
| <img src="captures/1.jpg" width="200"/> | **Icône de l'application** - Logo JNotes |
| <img src="captures/2.jpg" width="200"/> | **Écran principal** - Liste des matières par catégorie avec leurs notes |
| <img src="captures/3.jpg" width="200"/> | **Ajout d'une matière** - Dialogue de saisie avec nom, note et catégorie |
| <img src="captures/4.jpg" width="200"/> | **Sélection de catégorie** - Liste déroulante des catégories disponibles |
| <img src="captures/5.jpg" width="200"/> | **Gestion des catégories** - Ajout et suppression de catégories |

---

## 🛠️ Prérequis

Avant de commencer, assurez-vous d'avoir installé :

| Outil | Version minimale | Téléchargement |
|-------|------------------|----------------|
| **Android Studio** | Hedgehog (2023.1.1) | [Télécharger](https://developer.android.com/studio) |
| **JDK** | 17 ou supérieur | [Télécharger](https://adoptium.net/) |
| **Git** | 2.30+ | [Télécharger](https://git-scm.com/) |

---

## 📥 Installation
---
### 1️⃣ Cloner le projet


### Via HTTPS
git clone https://github.com/Johanes-mg/JNotes.git


### Accéder au dossier
cd JNotes

---
### 2️⃣ Ouvrir dans Android Studio

## Android Studio
Lancer le programme

Sélectionnez le dossier JNotes et faites vos modifs

## 📦 Génération de l'apk

### Nettoyer le projet et debug 

## Sur Windows (PowerShell ou CMD)
gradlew clean
gradlew assembleDebug

## Sur Linux
./gradlew clean
./gradlew assembleDebug

---
#### 📂 Où trouver l'APK Debug ?

~JNotes\app\build\outputs\apk\debug\app-debug.apk
---
## Auteur

Johanès Falitiana

## Licence

MIT
