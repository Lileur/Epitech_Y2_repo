# Last Outpost

Last Outpost est un prototype de survie 2D réalisé en Java avec libGDX. Le joueur collecte du bois, construit une base et affronte trois vagues de zombies.

## Fonctions disponibles

- carte créée avec LDtk ;
- déplacement, sprint avec énergie, caméra et zoom ;
- arbres destructibles et collecte du bois ;
- inventaire avec une hache et un marteau ;
- clôtures, portails et bâtiments constructibles ;
- ouverture des portails et soin auprès de l'entrepôt ;
- zombies avec poursuite, attaque, santé et récompense en métal ;
- trois vagues, victoire, défaite et redémarrage ;
- tests JUnit 5 et rapport JaCoCo.

## Installer sur un ordinateur neuf

Il faut installer seulement :

- Git ;
- un JDK 17, par exemple Eclipse Temurin 17.

Gradle est déjà fourni par le projet. Il ne faut pas l'installer séparément.

Vérifier Java :

```bash
java -version
```

La version affichée doit être Java 17.

Cloner et ouvrir le projet :

```bash
git clone https://github.com/EpitechBachelorPromo2028/B-OOP-301-PAR-3-1-2dgame-5.git
cd B-OOP-301-PAR-3-1-2dgame-5
```

Sur macOS ou Linux :

```bash
./gradlew clean build
./gradlew lwjgl3:run
```

Sur Windows :

```bat
gradlew.bat clean build
gradlew.bat lwjgl3:run
```

La première commande télécharge automatiquement libGDX, JUnit et les autres dépendances. Les ressources nécessaires au jeu sont déjà dans le dépôt.

## Créer une archive exécutable

```bash
./gradlew lwjgl3:distZip
```

L'archive est créée dans `lwjgl3/build/distributions/lwjgl3.zip`. Après extraction, lancer :

- Linux : `bin/lwjgl3` ;
- macOS : `JAVA_OPTS=-XstartOnFirstThread bin/lwjgl3` ;
- Windows : `bin\lwjgl3.bat`.

## Contrôles

| Action | Contrôle |
|---|---|
| Déplacement | `WASD`, `ZQSD` ou flèches |
| Courir | maintenir `Shift` en se déplaçant |
| Attaquer ou couper un arbre | clic gauche |
| Ouvrir un portail ou utiliser l'entrepôt | `E` |
| Changer l'objet en main | `X` |
| Inventaire | `I` |
| Construction | `B` |
| Catégorie de construction | `Tab` |
| Objet précédent ou suivant | flèches gauche et droite |
| Construire | clic gauche |
| Supprimer une construction | clic droit |
| Zoom | molette, `+` ou `-` |
| Pause | `Échap` |
| Recommencer après la fin | `R` |

## Tests, couverture et Javadoc

```bash
./gradlew core:test core:jacocoTestReport javadoc
```

Résultats :

- tests : `core/build/reports/tests/test/index.html` ;
- couverture : `core/build/reports/jacoco/test/html/index.html` ;
- Javadoc : `core/build/docs/javadoc/index.html`.

## Structure

- `core/` : règles du jeu, monde, entités et interface ;
- `lwjgl3/` : lancement sur ordinateur ;
- `assets/` : carte, sprites et police ;
- `docs/` : architecture, UML, conception et roadmap.

Le dossier local `assets/third_party/` reste ignoré car la licence TheLazyStone interdit sa redistribution. Le jeu actif n'en dépend plus.
