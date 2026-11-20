# Java avancé : projets

Ce dépôt contient mes projets du cours de Java avancé. Chaque projet est un projet Maven dans son propre dossier, avec son propre `README.md` qui liste les classes et justifie les choix de conception.

## Contenu du dépôt

| Projet | Dossier | Points | En une phrase | État |
|---|---|---|---|---|
| Particules | [`particule/`](particule/) | 8 | Des particules colorées se déplacent en plein écran et rebondissent entre elles. | Réalisé |
| Wa-Tor | [`wator/`](wator/) | 6 | Des thons et des requins vivent, se reproduisent et se mangent sur une planète recouverte d'eau. | Réalisé |
| Bataille navale | [`batailleNavale/`](batailleNavale/) | 6 | Deux camps posent leur flotte puis se tirent dessus à tour de rôle, contre le bot ou à deux, en français ou en anglais. | Jouable, en cours |

```
java/
├── README.md          ce fichier
├── .gitignore         ignore les dossiers target/ produits par Maven
├── particule/         projet Particules
│   ├── pom.xml
│   ├── README.md      classes et choix de conception
│   └── src/main/java/
│       ├── model/     la logique (aucun import JavaFX)
│       └── view/      l'affichage JavaFX
├── wator/             projet Wa-Tor (même organisation)
│   ├── pom.xml
│   ├── README.md      classes et choix de conception
│   └── src/main/java/
│       ├── model/     la logique (aucun import JavaFX)
│       └── view/      l'affichage JavaFX
└── batailleNavale/    projet Bataille navale (même organisation)
    ├── pom.xml
    ├── README.md      classes et choix de conception
    └── src/main/java/
        ├── assets/    les images des bateaux
        ├── model/     la logique (aucun import JavaFX) et le fichier de données JSON
        └── view/      l'affichage JavaFX
```

## Lancer un projet

Il faut un JDK 21 ou plus et Maven ; JavaFX (et Gson pour la bataille navale) est téléchargé par Maven. Les commandes se lancent depuis le dossier du projet (celui qui contient son `pom.xml`), pas depuis la racine du dépôt :

| Projet | Commande |
|---|---|
| Particules | `cd particule` puis `mvn javafx:run` |
| Wa-Tor | `cd wator` puis `mvn javafx:run` |
| Bataille navale | `cd batailleNavale` puis `mvn javafx:run` |

Dans Particules et Wa-Tor, **Espace** met en pause et relance, et **Échap** quitte. Dans la bataille navale, on pose ses bateaux et on tire à la souris, **R** tourne le bateau en cours, **Espace** place toute la flotte au hasard et **Échap** quitte (voir son README). Pour seulement compiler : `mvn clean compile`.

## Les projets en bref

### Particules ([détails](particule/README.md))

150 particules de 8 px de rayon, lancées à 150 px/s dans une direction aléatoire, rebondissent sur les quatre bords de l'écran et les unes sur les autres. Le choc est élastique, à masses égales.

- **Notions travaillées :** encapsulation, collections et streams, interfaces (`Body`, vue en lecture seule du modèle) et lambdas.
- **Choix principal :** les rebonds ne font que renverser ou échanger des composantes de vitesse, donc la somme des carrés des vitesses reste constante.
- **Modèle :** `Body`, `Particle`, `ParticleColor`, `ParticleFactory`, `World`. **Vue :** `Main`, `WorldPane`.

### Wa-Tor ([détails](wator/README.md))

Une mer sans bord, en grille de cases de 10 px, où des thons et des requins agissent chacun une fois par tour, dans un ordre aléatoire. Un panneau affiche le tour, les populations et un graphique des 300 derniers tours.

- **Notions travaillées :** héritage et polymorphisme (`Animal`, `Tuna`, `Shark`), encapsulation, collections et streams.
- **Choix principal :** aucun test sur le type d'un animal. Chaque espèce redéfinit son comportement, et la mer ne distingue qu'une case vide d'une case occupée.
- **Modèle :** `Position`, `Species`, `Animal`, `Tuna`, `Shark`, `Sea`, `SeaPopulator`, `Census`, `History`, `World`. **Vue :** `Main`, `SeaPane`, `StatsPane`, `PopulationPane`, `Colors`.

### Bataille navale ([détails](batailleNavale/README.md))

Sujet libre. Un menu permet de choisir la langue (français ou anglais), le mode de jeu (Classique 10 × 10, Avancé 15 × 15, Apocalypse 20 × 20, avec une flotte de 5 à 9 bateaux) et les joueurs (Solo contre le bot, ou Multijoueur à deux sur le même écran). Chaque camp pose sa flotte, puis ils tirent à tour de rôle, et un tir qui touche permet de rejouer. La première flotte entièrement coulée perd.

- **Notions travaillées :** héritage (`Bot` hérite de `Player`), encapsulation, énumérations (`Boat.Orientation`, `BoardGame.ShotResult`, `Game.Phase`), collections, lecture d'un fichier JSON (avec Gson) et de ressources, traduction en deux langues, générateur aléatoire injecté.
- **Choix principal :** toutes les données du jeu (bateaux, tailles de grille, flottes, textes en anglais et en français) sont dans un fichier JSON : le code ne contient ni nom de bateau, ni taille, ni flotte. Les bateaux ne sont pas des sous-classes : `BoatModel` est une donnée du JSON et `Boat` un bateau posé sur la grille.
- **Modèle :** `Parameter`, `BoatModel`, `Boat`, `BoatPower`, `BoardGame`, `Player`, `Bot`, `Game`. **Vue :** `Main`, `GameInterfaceGame`, `BoardView`, `BoatView`, `StatView`.
- **État :** jouable de bout en bout, avec les onze pouvoirs des bateaux en mode Apocalypse. Reste l'écran de statistiques.

## Notation

Les projets sont notés sur 20 points au total :

- Particules : 8 points ;
- Wa-Tor : 6 points ;
- Troisième projet : 6 points, au choix entre le sujet qui sera ajouté plus tard et un sujet libre (à faire valider par l'enseignant avant de commencer). J'ai choisi un sujet libre : la bataille navale.

## Règles communes à tous les projets

- On part de zéro : aucun code de départ n'est fourni, et la conception fait partie du travail.
- Ce sont des projets de Java, pas de JavaFX. JavaFX sert uniquement à afficher ; toute la logique est écrite en Java, dans des classes qui ne connaissent pas JavaFX.
- Deux paquetages au minimum : `model` pour la logique, `view` pour l'affichage. Aucun import `javafx` dans `model`.
- Le code est en anglais : noms de classes, de méthodes, de variables et commentaires. Les README sont en français.

### Comment elles sont respectées

| Règle | Particules | Wa-Tor | Bataille navale |
|---|---|---|---|
| Logique dans `model`, affichage dans `view` | `model` : 5 classes, `view` : 2 | `model` : 10 classes, `view` : 5 | `model` : 8 classes et le fichier JSON, `view` : 5 |
| Aucun import `javafx` dans `model`, et `model` n'utilise pas `view` | oui | oui | oui (`model` utilise Gson, pas JavaFX) |
| Les objets du modèle ne sont pas des formes JavaFX | `Particle` n'hérite de rien et ne contient aucun `Circle` | `Animal` et ses sous-classes n'ont aucune dépendance JavaFX | `Boat` n'hérite de rien : c'est `BoatView` qui l'affiche |
| Pas de `instanceof` | oui | oui, ni `switch` ni `if` sur le type d'un animal | non : `Game` teste `instanceof Bot` pour savoir si c'est au bot de jouer, et `GameInterfaceGame` teste `instanceof Stage` |
| Attributs privés, aucune variable `static` modifiable | oui | oui | attributs privés : oui. Variables `static` modifiables : la langue choisie (`Parameter`) et un cache d'images (`BoatView`) |
| Vue légère | environ 105 lignes (limite : environ 150) | environ 245 lignes (limite : environ 250) | environ 750 lignes, dont 460 pour `GameInterfaceGame` (menu, partie et pouvoirs) |
| Le modèle fonctionne sans fenêtre | `World.step(dt)` | `World.nextTurn()` | `Game.shoot(colonne, ligne)` et `Game.playBot()` |

Les choix de conception de la bataille navale sont détaillés dans [son README](batailleNavale/README.md).
