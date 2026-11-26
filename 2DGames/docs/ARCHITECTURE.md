# Architecture

## Modules

- `core` contient tout le jeu indépendant du système d'exploitation.
- `lwjgl3` crée la fenêtre et démarre le jeu sur ordinateur.
- `assets` contient les fichiers lus par libGDX.

## Packages

| Package | Rôle |
|---|---|
| `game` | cycle du jeu, vagues et chargement des textures |
| `ui` | écrans, HUD, inventaire, construction et pause |
| `world` | lecture de LDtk et objets du monde |
| `entity` | joueur, zombies, énergie et barres de vie |
| `building` | catalogue, placement et collisions |
| `interaction` | choix de la cible et interactions |
| `inventory` | bois et métal |
| `item` | outils tenus par le joueur |

`GameScreen` coordonne les systèmes. Chaque manager garde une responsabilité simple : `TreeManager` gère les arbres, `ConstructionManager` les constructions et `ZombieManager` les zombies.

```mermaid
flowchart LR
    Launcher[Lwjgl3Launcher] --> Game[LastOutpostGame]
    Game --> Menu[MainMenuScreen]
    Game --> Screen[GameScreen]
    Screen --> Map[LdtkMap]
    Screen --> Player
    Screen --> Trees[TreeManager]
    Screen --> Build[ConstructionManager]
    Screen --> Zombies[ZombieManager]
    Screen --> Waves[WaveManager]
```

Le projet utilise Java 17, libGDX 1.14.2, JUnit 5 et JaCoCo.
