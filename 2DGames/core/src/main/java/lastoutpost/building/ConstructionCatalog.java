package lastoutpost.building;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import lastoutpost.world.WorldEntityDefinition;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Charge automatiquement tous les objets disponibles pour la construction. */
public final class ConstructionCatalog {
    private static final String FENCES = "survivor/fences/individual";
    private static final String BUILDINGS = "survivor/ldtk/ldtk16/structures_16px.png";

    private ConstructionCatalog() {
    }

    public static List<WorldEntityDefinition> create() {
        List<WorldEntityDefinition> result = new ArrayList<>();
        FileHandle[] files = Gdx.files.internal(FENCES).list(".png");
        Arrays.sort(files, Comparator.comparing(FileHandle::name));

        for (int index = 0; index < files.length; index++) {
            Pixmap image = new Pixmap(files[index]);
            int width = image.getWidth();
            int height = image.getHeight();
            image.dispose();
            result.add(new WorldEntityDefinition(
                    "Fence" + (index + 1), width, height, 150, 0,
                    Math.max(2, width / 16), 0, true, files[index],
                    0, 0, width, height
            ));
        }

        addBuilding(result, "BuildingWorkshop", 208, 112, 16, 16, 20, 10, 300);
        addBuilding(result, "BuildingArmory", 176, 112, 240, 16, 25, 15, 350);
        addBuilding(result, "BuildingStorage", 176, 112, 16, 144, 18, 8, 250);
        addBuilding(result, "BuildingGenerator", 144, 96, 208, 144, 22, 18, 220);
        return result;
    }

    private static void addBuilding(
            List<WorldEntityDefinition> result,
            String name, int width, int height, int sourceX, int sourceY,
            int wood, int metal, int health
    ) {
        result.add(new WorldEntityDefinition(
                name, width, height, health, 0, wood, metal, true,
                Gdx.files.internal(BUILDINGS), sourceX, sourceY, width, height
        ));
    }
}
