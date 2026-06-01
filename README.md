# Lab21 - Android Sensors & Activity Recognition 🤖
>### Auteur : AIT OURAJLI MOHAMED

Bienvenue dans le dépôt du **Lab21** ! Ce projet Android avancé démontre comment exploiter pleinement le `SensorManager` et les capacités matérielles d'un smartphone moderne.

## 📸 Aperçu de l'Interface Graphique (Custom View)

![Screenshot Lab21 Sensors](screenshot.png)

## 🛠️ Architecture du Projet

Contrairement aux TP classiques avec des menus obsolètes, ce projet a été architecturé avec un **Navigation Drawer** moderne et un thème sombre (Dark/Neon Theme) optimisé pour l'affichage de graphiques de type "Tableau de bord".

L'application est divisée en plusieurs modules (Fragments) distincts pour maintenir un code propre et lisible :

1. **Liste des capteurs (`MaitoSensorsListFragment`)**
   - Interroge le `SensorManager` (TYPE_ALL) pour afficher la liste complète des capteurs physiques et virtuels du dispositif avec leurs propriétés techniques (Résolution, Puissance, Portée, etc.).

2. **Graphiques Environnementaux (`MaitoSensorGraphFragment`)**
   - Utilise une vue personnalisée dessinée à la main via `Canvas` (`MaitoLineChartView`) pour afficher de belles courbes lissées avec gradient.
   - Gère les capteurs : **Température**, **Humidité**, **Proximité**, et l'intensité du **Champ Magnétique**.
   - *Bonus* : Si un capteur n'est pas présent physiquement, un simulateur organique très réaliste prend le relais automatiquement.

3. **Capteurs de Mouvement (`MaitoMotionSensorFragment`)**
   - Affiche les coordonnées 3D (X, Y, Z) et calcule la Norme globale.
   - Gère les capteurs : **Accéléromètre**, **Gravité** et **Gyroscope**.

4. **Boussole Numérique (`MaitoCompassFragment`)**
   - Combine les données de l'Accéléromètre et du Magnétomètre avec la méthode `getRotationMatrix` pour extraire l'Azimut et le traduire en point cardinal (Nord, Sud, etc.).

5. **Compteur de Pas (`MaitoStepCounterFragment`)**
   - Demande la permission système `ACTIVITY_RECOGNITION`.
   - Utilise `TYPE_STEP_COUNTER` pour calculer les pas effectués depuis l'allumage du téléphone et pendant la session en cours.

6. **Reconnaissance d'Activité (`MaitoActivityRecognitionFragment`)**
   - Utilise un filtre passe-bas (Low-pass filter) mathématique pour isoler et supprimer la gravité terrestre des données de l'accéléromètre.
   - Analyse la variance et l'écart-type sur une fenêtre temporelle pour détecter si l'utilisateur est : **Stable**, **En train de marcher**, **En train de sauter**, ou si le téléphone est **posé à plat**.

## 🚀 Installation & Utilisation

1. Ouvrez ce dossier avec **Android Studio**.
2. Lancez le projet sur un vrai téléphone ou sur l'Émulateur Android.
3. Glissez depuis la gauche de l'écran pour ouvrir le **Menu Latéral (Navigation Drawer)**.
4. Naviguez entre les différents capteurs.
5. Sur un émulateur, utilisez les "Extended Controls" (les 3 petits points dans la barre d'outils de l'émulateur) -> Onglet *Virtual Sensors* pour simuler le mouvement, la boussole, etc.

---
*Réalisé pour valider les compétences en manipulation matérielle Android (Sensors, Canvas, Activity Recognition).*
