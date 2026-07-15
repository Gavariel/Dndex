# Grimoire D&D

Encyclopédie Android privée des créatures de Donjons & Dragons — bestiaire illustré,
Pokédex fantasy et grimoire moderne. Voir `CLAUDE.md` pour les règles du projet.

## Ouvrir le projet

1. Android Studio (Ladybug ou plus récent recommandé).
2. Ouvrir le dossier racine du dépôt — le projet est un module Gradle unique `app`.
3. Laisser Android Studio synchroniser Gradle (télécharge AGP, AndroidX, Compose, Room,
   Hilt, Coil, kotlinx.serialization).
4. Lancer la configuration `app` sur un émulateur ou un appareil (API 26 minimum).

## Commandes

```
./gradlew assembleDebug   # build debug
./gradlew test            # tests unitaires (JVM)
./gradlew connectedAndroidTest  # tests instrumentés (navigation), nécessite un appareil/émulateur
./gradlew lint
```

## État de la vérification de compilation

Ce squelette a été développé dans un environnement d'exécution sans accès réseau à
`dl.google.com` / `maven.google.com` (politique du bac à sable), qui héberge l'Android
Gradle Plugin et toutes les bibliothèques AndroidX/Compose/Room/Hilt/DataStore. Il n'a
donc **pas été possible d'exécuter `./gradlew assembleDebug` dans cet environnement** :
la résolution des dépendances échoue dès la récupération du plugin AGP.

Pour compenser, la couche indépendante d'Android (modèle de domaine, mappers JSON,
`FilterCreatures`, `BuildFilterOptions`, et `CreatureRepositoryImpl` avec de faux DAO/source
d'assets) a été compilée et testée réellement avec un compilateur Kotlin autonome
(`kotlin-compiler-embeddable` + `kotlinx-serialization` + JUnit, récupérés depuis Maven
Central) : **29 tests unitaires passent**. Les fichiers Compose/Android (écrans, ViewModels,
DI Hilt, Room) ont été relus avec soin et vérifiés pour les références manquantes
(ressources `R.string`/`R.drawable`, imports, équilibrage des accolades), mais n'ont pas pu
être compilés faute d'accès aux dépendances AndroidX. **Merci de lancer un premier
`./gradlew assembleDebug` dans Android Studio et de me signaler toute erreur** — le point le
plus probable est une divergence de version entre AGP/Compose/Kotlin/Hilt/KSP, facile à
corriger.

## Jeu de données de démonstration

16 créatures du SRD 5.2.1 (CC BY 4.0) dans `app/src/main/assets/creatures/creatures.json`,
saisies à partir d'un miroir Markdown CC BY du SRD officiel (voir le point ouvert sur les
sources dans la conversation). Aucune illustration n'est actuellement renseignée : le champ
`mainImage` est absent pour toutes les créatures et l'application affiche systématiquement
l'image de remplacement — voir la conversation pour la décision à prendre sur les images.
