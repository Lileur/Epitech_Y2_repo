package lastoutpost.world;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.List;

/** Gère les arbres qui donnent du bois. */
public final class TreeManager implements Disposable {

    private static final float INTERACTION_DISTANCE = 85f;

    private final List<Tree> trees = new ArrayList<>();
    private final EntityTextures textures = new EntityTextures();
    private final WorldEntityDefinition defaultTree;

    public TreeManager(LdtkMap map) {
        defaultTree = map.findDefinition("Trees");
        textures.load(defaultTree);

        for (WorldObjectData object : map.getWorldObjects()) {
            if ("Tree".equals(object.getType()) || "Trees".equals(object.getType())) {
                textures.load(object.getDefinition());
                trees.add(new Tree(
                        object.getDefinition(),
                        object.getX(),
                        object.getY(),
                        object.getHealth(),
                        object.getResourceAmount()
                ));
            }
        }

        if (trees.isEmpty()) {
            addExampleTrees(map.getWidth(), map.getHeight());
        }
    }

    private void addExampleTrees(int mapWidth, int mapHeight) {
        float centerX = mapWidth / 2f;
        float centerY = mapHeight / 2f;

        trees.add(new Tree(defaultTree, centerX + 40f, centerY - 24f, 100, 5));
        trees.add(new Tree(defaultTree, centerX - 80f, centerY - 48f, 100, 5));
        trees.add(new Tree(defaultTree, centerX - 8f, centerY + 48f, 100, 5));
    }

    public Tree findNearTree(float playerX, float playerY) {
        Tree nearest = null;
        float nearestDistance = INTERACTION_DISTANCE;

        for (Tree tree : trees) {
            float distance = tree.distanceTo(playerX, playerY);

            if (distance <= nearestDistance) {
                nearest = tree;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    public void remove(Tree tree) {
        trees.remove(tree);
    }

    public void addTree(float x, float y, int health, int woodAmount) {
        trees.add(new Tree(defaultTree, x, y, health, woodAmount));
    }

    public boolean removeAt(float x, float y) {
        for (Tree tree : trees) {
            if (tree.contains(x, y)) {
                trees.remove(tree);
                return true;
            }
        }

        return false;
    }

    public void render(SpriteBatch batch) {
        for (Tree tree : trees) {
            textures.draw(batch, tree.getDefinition(), tree.getX(), tree.getY());
        }
    }

    @Override
    public void dispose() {
        textures.dispose();
    }
}
