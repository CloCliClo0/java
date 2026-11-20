# Bataille navale

Deux camps posent leur flotte sur une grille, puis tirent à tour de rôle sur la grille de l'autre. Le premier dont toute la flotte est coulée perd. On joue contre le bot (Solo) ou à deux sur le même écran (Multijoueur), en français ou en anglais, sur une grille de 10 × 10, 15 × 15 ou 20 × 20.

```
cd batailleNavale
mvn javafx:run
```

La commande se lance depuis ce dossier (celui qui contient `pom.xml`). Maven télécharge JavaFX et Gson, la bibliothèque qui lit le fichier JSON.

## Le jeu

**Le menu** propose trois choix, puis le bouton **Jouer** :
- **Langue :** English ou French. Tout l'écran est traduit, y compris le nom des bateaux.
- **Mode de jeu :** la taille de la grille et la flotte de chaque camp.
- **Joueurs :** Solo (contre le bot) ou Multijoueur (deux joueurs sur le même écran).

| Mode | Grille | Flotte de chaque camp |
|---|---|---|
| Classique | 10 × 10 | Destroyer, Sous-marin, Croiseur, Cuirassé, Porte-avions (5 bateaux, 17 cases) |
| Avancé | 15 × 15 | Destroyer, Sous-marin nucléaire, Frégate, Croiseur, Cuirassé, Porte-avions, Navire de ravitaillement (7 bateaux, 23 cases) |
| Apocalypse | 20 × 20 | Les neuf bateaux (27 cases) |

| Bateau | Taille | | Bateau | Taille |
|---|---|---|---|---|
| Patrouilleur | 1 | | Sous-marin | 3 |
| Destroyer | 2 | | Navire de ravitaillement | 3 |
| Frégate | 2 | | Cuirassé | 4 |
| Croiseur | 3 | | Sous-marin nucléaire | 4 |
| | | | Porte-avions | 5 |

**Le placement.** Chaque joueur pose ses bateaux un par un. Un aperçu suit la souris : vert si le bateau peut être posé là, rouge sinon. Un bateau est horizontal ou vertical, entièrement dans la grille, sans en chevaucher un autre. Le bot place les siens au hasard.

**La bataille.** Ma flotte est à gauche, la flotte adverse à droite. Les bateaux adverses restent cachés jusqu'à ce qu'ils soient coulés.
- **On rejoue tant qu'on touche :** un tir qui touche ou qui coule permet de tirer encore. Un tir à l'eau ou annulé passe la main. Une case déjà visée est refusée, et le tour n'est pas perdu.
- **À l'eau :** petit point gris-bleu. **Touché :** rond rouge. **Coulé :** toutes les cases du bateau passent en rond bleu.
- **En Solo,** le bot répond après un court délai, et rejoue lui aussi tant qu'il touche.
- **En Multijoueur,** un écran « Au tour de Joueur 2 » cache les grilles entre deux tours, pour que chacun ne voie que sa propre flotte.

**La fin.** Dès qu'une flotte est entièrement coulée, l'écran annonce le gagnant, montre la flotte adverse et propose de revenir au menu.

**Commandes :**
- **Clic sur sa grille :** pose le bateau en cours ;
- **R :** tourne le bateau (horizontal ou vertical), ou le Tir de barrage ;
- **Espace :** place toute la flotte au hasard ;
- **Clic sur la grille adverse :** tire sur cette case ;
- **Clic sur un pouvoir :** l'utilise à la place du tir (mode Apocalypse) ;
- **Échap :** quitter.

## Les pouvoirs (mode Apocalypse)

En Apocalypse, une barre de boutons sous les grilles propose les pouvoirs du joueur dont c'est le tour.
- **Une fois par partie :** chaque pouvoir ne sert qu'une fois.
- **À la place du tir :** utiliser un pouvoir prend tout le tour.
- **Bateau à flot :** un pouvoir n'est proposé que si son bateau n'est pas coulé.
- **Ciblage :** certains pouvoirs partent dès le clic sur leur bouton. Les autres demandent ensuite une case, et la zone visée s'affiche en orange au survol. Recliquer sur le bouton annule le choix.
- **Résultat :** l'écran indique combien de tirs sont à l'eau, touchés, coulés ou annulés.

| Pouvoir | Bateau | Effet | Cible |
|---|---|---|---|
| Nucléaire | Destroyer | Tire sur toutes les cases d'une zone de 4 × 4, recalée dans la grille. | une case adverse (centre de la zone) |
| Bombardement | Porte-avions | 8 tirs sur des cases adverses libres, au hasard. | aucune |
| Torpille | Porte-avions | 1 tir au hasard sur une case libre d'un bateau adverse à flot : il touche à coup sûr, sauf si un Blindage ou un Leurre l'arrête. Sans effet s'il ne reste aucune case possible. | aucune |
| Furtivité | Sous-marin | Pendant le tour adverse suivant, un tir sur le sous-marin compte « à l'eau ». | aucune |
| Tir de barrage | Croiseur | 3 cases alignées à partir de la case choisie, à l'horizontale ou à la verticale (R), recalées dans la grille. | une case adverse |
| Blindage | Cuirassé | Le premier tir qui touche le cuirassé est annulé, puis le blindage disparaît. | aucune |
| Reconnaissance aérienne | Porte-avions | Révèle une zone de 5 × 5 sans tirer : jaune s'il y a un bateau, blanc sinon. | une case adverse (centre de la zone) |
| Missile de croisière | Sous-marin nucléaire | 4 tirs sur des cases adverses libres, au hasard. | aucune |
| Brouillage | Frégate | L'adversaire ne peut pas utiliser de pouvoir à son tour suivant ; il tire normalement. | aucune |
| Réparation | Navire de ravitaillement | Une case touchée d'un de ses bateaux non coulés redevient intacte. | une case de sa propre grille |
| Leurre | Patrouilleur | Pendant le tour adverse suivant, un tir sur le patrouilleur est annulé. | aucune |

Sur sa propre grille, un bateau protégé est entouré : violet pour la Furtivité, doré pour le Blindage, orange pour le Leurre.

Un tir annulé par la Furtivité, le Blindage ou le Leurre ne marque pas la case : elle pourra être visée de nouveau. Sinon, le bateau protégé ne pourrait plus jamais couler et la partie ne finirait pas.

## Les données : `model/package-info.json`

Tout ce qui décrit le jeu est dans ce fichier, et non dans le code :

| Catégorie | Contenu |
|---|---|
| `boatModel` | Les neuf bateaux : id, nom en anglais et en français, longueur, largeur et image. |
| `boatPower` | Les onze pouvoirs : bateau lié (`shipId`), nom, taille de la zone (`size`), nombre de tirs (`hitNumber`) et type (`type`). |
| `gameMode` | Les trois modes : taille de la grille, flotte à placer (id et quantité de chaque bateau), pouvoirs autorisés ou non. |
| `playerMode` | Solo ou Multijoueur, avec le nombre de joueurs humains. |
| `language` | Les langues proposées dans le menu. |
| `text` | Tous les textes de l'écran, en anglais et en français. |

Les images des bateaux sont dans `src/main/java/assets/`, dessinées à l'horizontale. Le `pom.xml` copie le JSON et les images à côté des classes compilées, pour que le programme les lise avec `getResourceAsStream`.

## Les classes

### Paquetage `model` (toute la logique, aucun import JavaFX)

| Classe | Rôle |
|---|---|
| `Parameter` | Lit le fichier JSON une seule fois et garde la langue choisie. Donne le nom traduit d'un élément (`getWord`), les textes de l'écran (`getText`) et les données d'un mode de jeu ou de joueurs. |
| `BoatModel` | Un bateau du JSON : id, longueur, largeur et image. Son nom suit la langue choisie. `getFleet(mode)` donne la flotte d'un mode de jeu. |
| `Boat` | Un bateau posé : son modèle, sa case de départ, son orientation (`Boat.Orientation`), ses morceaux touchés et sa protection (`Boat.Protection` : aucune, furtivité, blindage ou leurre). Il sait s'il occupe une case, s'il tient dans la grille, s'il en chevauche un autre, s'il est coulé, et réparer un morceau. |
| `BoardGame` | La grille d'un camp, à la taille du mode de jeu : ses bateaux, les tirs reçus et les cases révélées. Elle refuse une pose invalide, place une flotte au hasard, reçoit un tir et dit si toute la flotte est coulée. Un tir renvoie un `BoardGame.ShotResult` : à l'eau, touché, coulé, annulé ou déjà visé. Elle calcule aussi les zones des pouvoirs (carré, ligne). |
| `BoatPower` | Un pouvoir du JSON : son bateau, sa taille, son nombre de tirs et son type (`BoatPower.Type`). `use` applique son effet et renvoie le résultat de chaque tir. |
| `Player` | Un joueur : son nom, sa grille, les bateaux qu'il lui reste à placer, les pouvoirs déjà utilisés, s'il est brouillé, et ses statistiques (tirs, touchés, bateaux coulés). |
| `Bot` | Un `Player` qui place sa flotte au hasard et choisit ses tirs seul. Il n'utilise pas de pouvoirs. |
| `Game` | La partie : les deux joueurs (le second est un `Bot` en Solo), la phase (`PLACEMENT`, `BATTLE`, `FINISHED`), le joueur dont c'est le tour et le gagnant. `usePower` vérifie qu'un pouvoir est permis, l'applique et passe la main ; à chaque changement de tour, elle met fin au brouillage et aux protections d'un tour. |

### Paquetage `view` (affichage uniquement)

| Classe | Rôle |
|---|---|
| `Main` | Lance l'application et ouvre la fenêtre. La classe JavaFX est une classe interne (`Main.App`), ce qui permet aussi de lancer le jeu avec le bouton Run de VS Code. |
| `GameInterfaceGame` | Tout l'écran : le menu (`languageButton`, `displayGameModeSelection`, `displayPlayerModeSelection`, `startButton`), puis la partie (`displayGameBoard`) : les deux grilles, la barre des pouvoirs, les messages, l'écran de passage en Multijoueur et la fin. Elle relaie les clics et les touches à `Game`. |
| `BoardView` | Une grille : l'eau, les bateaux, l'aperçu du bateau à poser, la zone visée par un pouvoir, les cases révélées, les bateaux protégés et les tirs. Un paramètre dit si les bateaux sont cachés (grille adverse). Elle transforme un clic en colonne et ligne. |
| `BoatView` | Un bateau : son image, à la longueur du bateau, tournée de 90° s'il est vertical et transparente quand il est coulé. |
| `StatView` | Ébauche de l'écran de statistiques, pas encore reliée au jeu. |

## Choix de conception

**Les données du jeu sont dans un fichier JSON.**
Le code ne contient aucun nom de bateau, aucune taille de bateau ni de grille, et aucune flotte. Pour ajouter un bateau ou un mode de jeu, il suffit de compléter le JSON (et d'ajouter l'image du bateau).

**Deux langues, choisies dans le menu.**
Chaque nom et chaque texte du JSON existe en anglais et en français. `Parameter` garde la langue choisie dans une variable `static`, partagée par tout le jeu, pour que n'importe quelle classe puisse obtenir un texte sans qu'on lui passe un objet. Les noms sont traduits au moment de l'affichage, donc changer de langue retraduit tout.

**Un modèle de bateau n'est pas un bateau posé.**
`BoatModel` est une donnée du JSON, partagée par tous les bateaux du même type. `Boat` est un bateau posé sur une grille, avec sa position et ses touches. Les bateaux se comportent tous pareil (occuper des cases, être touché, couler) : seuls leur taille, leur nom et leur image changent, donc il n'y a pas de sous-classe par type de bateau.

**La grille garantit les règles.**
`BoardGame` refuse un bateau qui sort de la grille ou qui en chevauche un autre, et un deuxième tir sur la même case. Ni la vue ni le bot n'ont à le vérifier.

**Le tour de jeu est dans le modèle, et fonctionne sans fenêtre.**
`Game` tient la phase de la partie, passe d'un joueur à l'autre et décide de la fin. On peut jouer une partie complète sans JavaFX (`placeFleetRandomly`, `shoot`, `playBot`). Seuls les délais d'affichage sont dans la vue.

**Le bot ne regarde que ce qu'un joueur sait.**
Il ne lit que les cases déjà visées : si elles ont touché, et si le bateau touché est coulé. Il tire au hasard sur une case libre. Dès qu'un bateau est touché sans être coulé, il tire au hasard sur une case voisine (haut, bas, gauche, droite) d'une case touchée, et il revient au hasard une fois le bateau coulé. Sur 300 parties en mode Classique, il gagne en 63 tirs en moyenne, contre 95 en tirant au hasard.

**Le bot est un joueur.**
`Bot` hérite de `Player` : il a une grille, une flotte et des statistiques comme un humain, et choisit seulement ses tirs lui-même. `Game` teste `instanceof Bot` pour savoir si c'est au bot de jouer.

**La grille adverse est cachée par la vue.**
`BoardView` reçoit la grille adverse complète et ne dessine pas les bateaux qui ne sont pas coulés. Les tirs, eux, sont toujours dessinés. En Multijoueur, l'écran de passage évite que le joueur suivant voie la flotte de l'autre.

**Pas de contrôles JavaFX.**
Le `pom.xml` ne contient que `javafx-graphics`. Les boutons du menu sont donc dessinés avec un rectangle et un texte.

**Les chiffres ne sont écrits qu'une fois.**

| Constante | Valeur | Où |
|---|---|---|
| Taille des grilles, flottes, tailles des bateaux | voir le tableau des modes | `package-info.json` |
| `MAX_CELL_SIZE` (taille maximale d'une case) | 40 px | `GameInterfaceGame` |
| `MAX_BOARD_SIZE` (taille maximale d'une grille) | 480 px, donc des cases de 40, 32 et 24 px selon le mode | `GameInterfaceGame` |
| `BOT_DELAY` (délai avant le tir du bot) | 700 ms | `GameInterfaceGame` |
| `HAND_OVER_DELAY` (délai avant l'écran de passage) | 1 200 ms | `GameInterfaceGame` |
| `MAX_PLACEMENT_ATTEMPTS` (essais pour placer un bateau au hasard) | 10 000 | `BoardGame` |

**Le hasard est injecté.**
`Bot` et `BoardGame.placeRandomly` reçoivent leur générateur aléatoire, ce qui permet de rejouer une partie avec une graine.

## Règles du jeu et où elles sont garanties

| Règle | Garantie |
|---|---|
| Un bateau reste dans la grille et ne chevauche pas un autre bateau | `BoardGame.canPlace`, qui s'appuie sur `Boat.fitsIn` et `Boat.overlaps`. |
| Chaque joueur pose exactement la flotte de son mode | `Player.placeBoat` refuse un bateau qui n'est pas dans sa liste à placer. |
| Une case ne se vise qu'une fois, sans perdre son tour | `BoardGame.shoot` renvoie `ALREADY_SHOT`, et `Game` ne change pas de joueur. |
| On rejoue après un tir qui touche ; la main passe après un tir à l'eau ou annulé | `Game.shoot` garde le même joueur après `HIT` ou `SUNK`, et passe la main après `MISS` ou `BLOCKED`. |
| Un pouvoir prend tout le tour, même s'il touche | `Game.usePower` passe toujours la main. |
| Un bateau est coulé quand tous ses morceaux sont touchés | `Boat.isSunk`. |
| La partie finit dès qu'une flotte est coulée | `BoardGame.isFleetSunk`, puis `Game` passe en phase `FINISHED`. |
| On ne tire pas pendant le placement, ni pendant le tour du bot | `Game` refuse l'action hors de la bonne phase, et la vue ignore les clics pendant le tour du bot. |
| Un pouvoir n'existe qu'en Apocalypse, une fois par partie, si son bateau est à flot et si le joueur n'est pas brouillé | `Game.usePower` et `Player.canUse`. |
| Une case déjà tirée ne l'est pas une deuxième fois, même par un pouvoir | `BoatPower.use` ne tire que sur les cases libres (`BoardGame.getFreeCells`). |
| Une réparation ne vise qu'une case touchée d'un bateau non coulé | `BoardGame.repair` refuse sinon ; le pouvoir n'est pas consommé et le joueur garde son tour. |

## Ce qui reste à faire

- **L'écran de statistiques :** `Player` compte déjà les tirs, les touchés et les bateaux coulés, mais `StatView` n'est pas encore écrite ni reliée au jeu.
- **Les pouvoirs du bot :** en Solo, seul le joueur humain utilise des pouvoirs.
