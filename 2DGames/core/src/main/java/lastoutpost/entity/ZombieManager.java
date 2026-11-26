package lastoutpost.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import lastoutpost.building.ConstructionManager;
import lastoutpost.inventory.ResourceInventory;
import lastoutpost.item.ItemType;
import lastoutpost.world.LdtkMap;
import lastoutpost.world.WorldObjectData;

import java.util.ArrayList;
import java.util.List;

/** Connecte les zombies de la carte avec le jeu. */
public final class ZombieManager implements Disposable {

    private final List<Zombie> zombies = new ArrayList<>();
    private final List<Vector2> spawnPoints = new ArrayList<>();

    public ZombieManager(LdtkMap map) {
        for (WorldObjectData object : map.getWorldObjects()) {
            if ("Zombies".equals(object.getType())) {
                spawnPoints.add(new Vector2(object.getX(), object.getY()));
            }
        }
    }

    /** Cree une nouvelle vague dans les positions preparees dans LDtk. */
    public void spawnWave(int amount) {
        zombies.clear();

        for (int index = 0; index < amount && !spawnPoints.isEmpty(); index++) {
            Vector2 point = spawnPoints.get(index % spawnPoints.size());
            zombies.add(new Zombie(point.x, point.y));
        }
    }

    public void update(
            float delta,
            Player player,
            int mapWidth,
            int mapHeight,
            ConstructionManager buildings
    ) {
        for (int index = zombies.size() - 1; index >= 0; index--) {
            Zombie zombie = zombies.get(index);
            zombie.update(delta, player, mapWidth, mapHeight, buildings);

            if (zombie.isDead()) {
                zombies.remove(index);
            }
        }
    }

    public void render(SpriteBatch batch) {
        for (Zombie zombie : zombies) {
            zombie.render(batch);
        }
    }

    public int size() {
        return zombies.size();
    }

    public boolean attackNearest(Player player, ResourceInventory inventory) {
        ItemType weapon = player.getHeldItem();

        if (!weapon.canAttack()) {
            return false;
        }

        Zombie zombie = findNearest(player, weapon.getRange());

        if (zombie == null) {
            return false;
        }

        zombie.takeDamage(weapon.getDamage());

        if (zombie.isDead()) {
            zombies.remove(zombie);
            inventory.addMetal(2);
        }

        return true;
    }

    public float distanceToNearest(Player player, float range) {
        Zombie zombie = findNearest(player, range);
        return zombie == null ? Float.MAX_VALUE : distanceTo(zombie, player);
    }

    private Zombie findNearest(Player player, float range) {
        Zombie nearest = null;
        float nearestDistance = range;

        for (Zombie zombie : zombies) {
            float distance = distanceTo(zombie, player);

            if (distance <= nearestDistance) {
                nearest = zombie;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    private float distanceTo(Zombie zombie, Player player) {
        float distanceX = zombie.getCenterX() - player.getCenterX();
        float distanceY = zombie.getCenterY() - player.getCenterY();
        return (float) Math.sqrt(distanceX * distanceX + distanceY * distanceY);
    }

    @Override
    public void dispose() {
        Zombie.disposeAssets();
    }
}
