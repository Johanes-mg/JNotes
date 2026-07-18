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

### 1️⃣ Cloner le projet

```bash
# Via HTTPS
git clone https://github.com/Johanes-mg/JNotes.git

# Ou via SSH
git clone git@github.com:Johanes-mg/JNotes.git

# Accéder au dossier
cd JNotes

2️⃣ Ouvrir dans Android Studio

    Lancez Android Studio

    Cliquez sur "Open"

    Sélectionnez le dossier JNotes

    Attendez que le projet se charge (Gradle va télécharger les dépendances)

    ⏱️ Premier chargement : 2-5 minutes selon votre connexion

📦 Génération de l'APK - Tutoriel complet

Ce tutoriel vous guide étape par étape pour générer un fichier APK installable sur n'importe quel téléphone Android.
🟢 Étape 1 : Nettoyer le projet (Clean)

Cette étape supprime tous les fichiers compilés précédemment pour éviter les conflits.
bash

# Sur Windows (PowerShell ou CMD)
gradlew clean

# Sur Mac / Linux
./gradlew clean

Que fait cette commande ?

    Supprime le dossier app/build/

    Supprime le dossier build/

    Nettoie tous les fichiers temporaires

🟢 Étape 2 : Générer l'APK de débogage (Debug)

L'APK Debug est non signée et ne peut pas être publiée sur le Play Store, mais elle est parfaite pour :

    Tester sur votre téléphone

    Partager avec des amis pour des tests

    Faire des démonstrations

bash

# Sur Windows
gradlew assembleDebug

# Sur Mac / Linux
./gradlew assembleDebug

📂 Où trouver l'APK Debug ?
text

app/build/outputs/apk/debug/app-debug.apk

Chemin complet sur Windows :
text

D:\Creation\Kotlin\JNotes\app\build\outputs\apk\debug\app-debug.apk

🟢 Étape 3 : Générer l'APK de Release (signée)

L'APK Release est signée et optimisée pour la production. Elle est nécessaire pour :

    Publier sur le Google Play Store

    Distribuer officiellement l'application

    Obtenir des performances optimales

3.1 Créer une clé de signature (keystore)

Option A : Via Android Studio (Recommandé)

    Menu : Build → Generate Signed Bundle / APK

    Sélectionnez APK

    Cliquez sur "Create new..."

    Remplissez les champs :

        Key store path : Choisissez un emplacement (ex: jnotes.jks)

        Password : Choisissez un mot de passe (gardez-le précieusement !)

        Key alias : jnotes

        Key password : Choisissez un mot de passe (peut être le même)

        Validity : 25 ans (ou 10000 jours)

    Remplissez les informations du certificat (nom, ville, pays...)

    Cliquez sur OK

Option B : Via ligne de commande
bash

# Générer la clé de signature
keytool -genkey -v -keystore jnotes.jks -keyalg RSA -keysize 2048 -validity 10000 -alias jnotes

# Vous serez invité à entrer :
# - Mot de passe du keystore
# - Mot de passe de la clé
# - Informations du certificat (nom, organisation, ville, pays...)

3.2 Configurer les signatures dans le projet

Créez le fichier keystore.properties dans le dossier racine du projet :
properties

storePassword=VOTRE_MOT_DE_PASSE_KEYSTORE
keyPassword=VOTRE_MOT_DE_PASSE_CLE
keyAlias=jnotes
storeFile=../jnotes.jks

    ⚠️ IMPORTANT - SÉCURITÉ :

        Ajoutez keystore.properties à votre .gitignore

        Ne partagez JAMAIS votre fichier .jks ou vos mots de passe

        Sauvegardez ces informations dans un endroit sûr

3.3 Générer l'APK Release
bash

# Sur Windows
gradlew assembleRelease

# Sur Mac / Linux
./gradlew assembleRelease

📂 Où trouver l'APK Release ?
text

app/build/outputs/apk/release/app-release.apk

Chemin complet sur Windows :
text

D:\Creation\Kotlin\JNotes\app\build\outputs\apk\release\app-release.apk