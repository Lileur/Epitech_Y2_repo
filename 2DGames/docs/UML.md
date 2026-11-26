# UML

Ce diagramme représente les classes réellement présentes dans le projet.

```mermaid
classDiagram
    Game <|-- LastOutpostGame
    ScreenAdapter <|-- UiScreen
    UiScreen <|-- MainMenuScreen
    UiScreen <|-- GameScreen

    GameScreen *-- Player
    GameScreen *-- LdtkMap
    GameScreen *-- ResourceInventory
    GameScreen *-- InteractionManager
    GameScreen *-- TreeManager
    GameScreen *-- ConstructionManager
    GameScreen *-- ZombieManager
    GameScreen *-- WaveManager

    Player *-- Stamina
    Player --> ItemType
    Player --> HealthBar
    Zombie --> HealthBar
    ZombieManager *-- Zombie

    WorldEntity <|-- Tree
    WorldEntity <|-- PlacedEntity
    TreeManager *-- Tree
    ConstructionManager *-- PlacedEntity
    ConstructionManager --> ConstructionCatalog

    LdtkMap *-- WorldObjectData
    WorldObjectData --> WorldEntityDefinition
    InteractionManager --> Player
    InteractionManager --> ZombieManager
    InteractionManager --> TreeManager
    InteractionManager --> ConstructionManager
```

La composition est utilisée quand une classe possède et gère la durée de vie d'un objet. `WorldEntity` fournit la position et la collision communes aux arbres et aux constructions.
