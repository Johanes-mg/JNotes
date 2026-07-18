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

# Lancez Android Studio

Sélectionnez le dossier JNotes

## 📦 Génération de l'apk

🟢 Étape 1 : Nettoyer le projet (Clean)
### Sur Windows (PowerShell ou CMD)
gradlew clean

### Sur Mac / Linux
./gradlew clean

🟢 Étape 2 : Générer l'APK de débogage (Debug)
### Sur Windows
gradlew assembleDebug
### Sur Linux
./gradlew assembleDebug

#### 📂 Où trouver l'APK Debug ?
text

~JNotes\app\build\outputs\apk\debug\app-debug.apk