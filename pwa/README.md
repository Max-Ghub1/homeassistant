# Mon Home Assistant — Version PWA (iPhone, iPad, Android, Mac, PC)

Version **v1.2.0** — Application Web Progressive (PWA) autonome, sans serveur intermédiaire, hébergeable directement dans **Home Assistant OS**.

## Installation sur Home Assistant OS (2 minutes)

1. Copiez le dossier **`mon-ha/`** dans le répertoire `/config/www/` de votre Home Assistant OS (via l'extension **Samba Share**, **Studio Code Server** ou **File Editor**).
   - Chemin final : `/config/www/mon-ha/index.html`
2. Redémarrez Home Assistant OS si le dossier `www/` n'existait pas encore.
3. Ouvrez l'adresse suivante dans **Safari** sur votre **iPhone** ou **iPad** :
   - En local : `http://homeassistant.local:8123/local/mon-ha/index.html` (ou `http://192.168.x.x:8123/local/mon-ha/index.html`)
   - À distance (Nabu Casa) : `https://<votre-url>.ui.nabu.casa/local/mon-ha/index.html`

## Installer sur l'écran d'accueil iPhone / iPad

1. Dans **Safari**, appuyez sur le bouton **Partager** (icône carré avec flèche vers le haut).
2. Sélectionnez **Sur l'écran d'accueil**, puis **Ajouter**.
3. L'icône **Mon HA** apparaît sur votre écran d'accueil et s'ouvre en plein écran comme une vraie application iOS/iPadOS (sans expiration et sans Mac).

## Connexion à Home Assistant OS

1. Dans l'application, appuyez sur l'icône **⚙️ Paramètres** en haut à droite.
2. Désactivez le **Mode Démo**.
3. Collez votre **Jeton d'accès longue durée** (créé dans *Home Assistant → Profil → Sécurité*).
4. *(Optionnel)* Ajoutez votre **URL Externe** (Nabu Casa / HTTPS) pour la bascule automatique hors Wi-Fi.
5. Appuyez sur **Tester & Découvrir les entités**, sélectionnez vos entités en 1 clic, puis **Enregistrer**.
