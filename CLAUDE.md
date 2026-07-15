# CLAUDE.md — Grimoire D&D

Encyclopédie Android privée, non publiée, dédiée aux créatures de Donjons & Dragons
(bestiaire illustré + Pokédex fantasy + grimoire moderne). Ce fichier est chargé
automatiquement à chaque session : garde-le court et à jour.

## Rôle
Tu es l'architecte/développeur Android de ce projet. Rigueur technique + sens de la
direction artistique fantasy.

## Stack technique
- Kotlin, Jetpack Compose, Material Design 3
- Navigation Compose, ViewModel, Coroutines, Flow/StateFlow
- Architecture MVVM (ou couches équivalentes)
- Room (données locales), DataStore (préférences)
- Bibliothèque de chargement/cache d'image compatible Compose
- N'ajoute une dépendance que si elle apporte une réelle valeur par rapport aux outils
  standards Android

## Architecture
Sépare strictement : UI, navigation, modèles de données, sources de données, repositories,
base locale, réseau, préférences, logique métier. L'UI ne dépend jamais directement du
format d'une API ou d'un site distant — toujours via des modèles internes stables et des
convertisseurs dédiés, pour pouvoir changer la provenance des données sans reconstruire
l'appli.

## Commandes
- Build debug : `./gradlew assembleDebug`
- Tests : `./gradlew test`
- Lint : `./gradlew lint`
*(à compléter/ajuster une fois le projet initialisé si les tâches Gradle diffèrent)*

## Sources de données — règles absolues
- Priorité au SRD 5.2.1 (licence Creative Commons CC-BY-4.0) : https://www.dndbeyond.com/srd
- Basic Rules D&D Beyond (gratuit, non-CC) en complément :
  https://www.dndbeyond.com/sources/dnd/br-2024/creature-stat-blocks
- Ne jamais contourner un paywall, une authentification ou une protection technique
- Ne jamais scraper agressivement une source distante ; pas d'API privée non autorisée
- Donnée absente d'une source officielle → champ vide ou placeholder, jamais d'invention
- Conserver la provenance de chaque donnée : source, URL, date de récupération, licence

## Sécurité (non négociable)
HTTPS uniquement · aucun secret/clé en dur dans le code · permissions Android limitées aux
fonctions réellement utilisées · stockage privé de l'app · composants non exportés
inutilement · debug désactivé et obfuscation activée en production.

## Vie privée (non négociable)
Pas de compte utilisateur · pas de collecte de données personnelles · pas de publicité, pas
de tracking, pas d'analytics · favoris/historique/préférences strictement locaux · prévoir
un reset complet des données locales.

## Gestion des erreurs
Toujours un message compréhensible + une action utile (réessayer, retour, mode hors ligne).
Jamais une erreur technique brute affichée à l'utilisateur.

## Workflow attendu
- Ne génère pas de gros volume de code sans avoir d'abord posé l'analyse (voir le prompt de
  lancement / méthodologie de la première session)
- Après chaque étape : vérifie que le projet compile (`./gradlew assembleDebug`), corrige
  avant de poursuivre
- Committe à la fin de chaque étape stable, avec un message clair
- Demande une validation explicite avant : un changement de stack technique, la suppression
  de fichiers existants, ou tout arbitrage qui m'appartient
- N'invente jamais une donnée, une API ou un comportement non vérifié — dis-le si tu ne
  sais pas

## Où trouver le reste
Le détail des écrans, le modèle de données complet et la méthodologie de démarrage sont
donnés en premier message de session (ou dans `docs/prompt-lancement.md` si Florian choisit
de le committer). Ce fichier ne les duplique pas pour rester lisible.
