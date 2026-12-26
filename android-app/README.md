# Mon Home Assistant (Android — Téléphone & Tablette)

Application Android native (Kotlin + Jetpack Compose + Material 3) conçue pour piloter votre serveur **Home Assistant** personnel sur téléphone et tablette, avec une interface claire et chaleureuse.

## Fonctionnalités

- **Écran d'accueil adaptatif (Téléphone & Tablette)** :
  - Bandeau de statut en direct (lumières allumées, TV/Shield, aspirateur, météo)
  - Cartes cliquables permettant d'accéder aux réglages détaillés de chaque onglet
  - Barre de navigation flottante en bas d'écran
- **Éclairage Philips Hue** :
  - Aperçu immédiat sur l'écran d'accueil des **lumières actuellement allumées** avec leur luminosité
  - Onglet dédié avec filtrage par pièce, boutons *Tout allumer / Tout éteindre*, interrupteurs ON/OFF, curseurs de luminosité et ambiances Hue (*Détente, Lecture, Concentré, Cinéma, Nuit*)
- **Robot Aspirateur (Roborock / Xiaomi / Dreame)** :
  - Lancer un cycle, mettre en pause / interrompre, arrêter, retour à la base, localiser
  - Plan des pièces interactif, réglages de puissance d'aspiration et de débit d'eau
- **Météo géolocalisée sur 5 jours** :
  - Utilise le GPS / réseau du téléphone ou de la tablette + l'API **Open-Meteo** (gratuite, sans clé API)
  - Prévisions heure par heure + prévisions détaillées sur 5 jours avec barres de plage de températures
- **TV & NVIDIA Shield** :
  - Alimentation séparée TV et NVIDIA Shield, sélection de la source HDMI
  - Télécommande complète (pavé directionnel D-Pad, OK, Retour, Accueil, Menu, Lecture/Pause, Avance/Retour rapide, Volume & Muet)
  - Raccourcis d'applications Shield (*Netflix, YouTube, Prime Video, Disney+, Plex, Canal+, Spotify, Twitch*)

## Connexion à votre serveur Home Assistant

Par défaut, l'application démarre en **Mode Démo** pour vous permettre de tout tester immédiatement.

Pour connecter votre serveur Home Assistant :
1. Dans Home Assistant, ouvrez votre profil (en bas à gauche) → **Sécurité** → **Jetons d'accès longue durée** → *Créer un jeton*.
2. Dans l'application Android, appuyez sur l'icône **Paramètres** (en haut à droite).
3. Désactivez le **Mode Démo**.
4. Renseignez l'URL de votre serveur (ex. `http://192.168.1.50:8123` ou `http://homeassistant.local:8123`), votre jeton, et si besoin les identifiants de vos entités (`vacuum.roborock`, `media_player.tv_salon`, `media_player.nvidia_shield`, `remote.nvidia_shield`).
5. Appuyez sur **Tester la connexion**, puis **Enregistrer**.

## Accès hors de la maison (Tailscale)

L'application gère automatiquement deux adresses : elle essaie d'abord l'**URL locale** (rapide, sur le Wi-Fi de la maison) et bascule sur l'**URL externe** si la maison est injoignable. Le badge de l'écran d'accueil indique le mode actif (**Local** ou **Distant**).

Pour un accès à distance privé et chiffré, sans exposer Home Assistant sur Internet :

1. Installez l'application **Tailscale** sur le téléphone et connectez-la au même compte que votre instance Home Assistant (l'appareil Home Assistant est sur le même tailnet).
2. Dans les paramètres de l'application, renseignez comme **URL externe** l'adresse de Home Assistant sur le tailnet, par exemple `http://homeassistant.tailxxxx.ts.net` (ou son adresse `100.x.x.x`), avec le même jeton.
3. Laissez l'**URL locale** sur l'adresse du réseau de la maison (ex. `http://192.168.1.50`).
4. **Tester la connexion** doit répondre `API running. (Local)` à la maison et `API running. (Distant)` avec Tailscale actif hors de la maison.

Le trafic est chiffré de bout en bout par WireGuard (Tailscale) : le HTTP vers l'adresse tailnet ne sort jamais en clair sur Internet.

## Compilation de l'APK

```bash
gradle assembleDebug
```

L'APK généré se trouve dans :
`app/build/outputs/apk/debug/app-debug.apk`
