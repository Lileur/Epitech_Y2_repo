# Décisions techniques

- Java 17 et libGDX 1.14.2 restent les seules dépendances du jeu.
- Gradle Wrapper garantit la même version de Gradle pour toute l'équipe.
- LDtk sert à placer la carte, les arbres, les constructions et les points de départ des zombies.
- Scene2D sert aux menus et au HUD.
- Les règles simples restent dans de petites classes Java testables.
- Le jeu utilise trois vagues de 3, 5 et 8 zombies.
- Les ressources nécessaires sont intégrées au JAR pendant la compilation.
- Les fichiers TheLazyStone restent locaux à cause de leur licence.
