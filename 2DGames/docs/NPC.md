# Zombies

Les positions de départ viennent des 13 entités `Zombies` de la carte LDtk. `WaveManager` demande 3, puis 5, puis 8 zombies. `ZombieManager` crée les zombies dans les positions disponibles.

Un zombie :

- poursuit directement le joueur ;
- évite les constructions solides avec la collision actuelle ;
- attaque à courte distance toutes les secondes ;
- possède 3 points de vie ;
- donne 2 unités de métal après sa mort.

Il n'existe pas encore de recherche de chemin ni de survivant allié.
