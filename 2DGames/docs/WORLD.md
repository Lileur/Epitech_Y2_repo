# Monde

La carte active est `assets/maps/TESTMAPPRELAST.ldtk`. Le jeu lit le premier niveau, d'une taille de 2000 par 1584 pixels.

LDtk contient :

- les tuiles du sol ;
- les arbres et les buissons ;
- les clôtures, portails et bâtiments ;
- les 13 positions possibles des zombies.

`LdtkMap` transforme le JSON en tuiles et en `WorldObjectData`. Les managers créent ensuite les objets utiles. La texture du sol active se trouve dans `assets/survivor/environment/ground_green.png`.

Les anciennes cartes LDtk restent dans `assets/maps/` comme versions de travail. Seule `TESTMAPPRELAST.ldtk` est utilisée par le jeu.
