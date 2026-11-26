package lastoutpost.interaction;

import lastoutpost.building.ConstructionManager;
import lastoutpost.building.PlacedEntity;
import lastoutpost.entity.Player;
import lastoutpost.entity.ZombieManager;
import lastoutpost.inventory.ResourceInventory;
import lastoutpost.item.ItemType;
import lastoutpost.world.Tree;
import lastoutpost.world.TreeManager;

/** Vérifie l'objet en main et lance une interaction. */
public final class InteractionManager {

    private static final int MAX_PLAYER_HEALTH = 10;
    private static final int BUILDING_HEAL = 3;

    private final TreeManager trees;
    private final ResourceInventory inventory;
    private final ConstructionManager construction;
    private final ZombieManager zombies;
    private String message = "Approchez-vous d'un objet";

    public InteractionManager(
            TreeManager trees,
            ResourceInventory inventory,
            ConstructionManager construction,
            ZombieManager zombies
    ) {
        this.trees = trees;
        this.inventory = inventory;
        this.construction = construction;
        this.zombies = zombies;
    }

    public void primaryInteraction(Player player) {
        Tree tree = trees.findNearTree(player.getCenterX(), player.getCenterY());
        float treeDistance = tree == null
                ? Float.MAX_VALUE
                : tree.distanceTo(player.getCenterX(), player.getCenterY());
        float zombieDistance = zombies.distanceToNearest(
                player,
                player.getHeldItem().getRange()
        );

        if (zombieDistance <= treeDistance
                && zombies.attackNearest(player, inventory)) {
            message = "Zombie frappe";
            return;
        }

        if (tree == null) {
            message = "Aucune cible a proximite";
            return;
        }

        if (player.getHeldItem() != ItemType.AXE) {
            message = "Il faut tenir une hache";
            return;
        }

        tree.hit();

        if (tree.isCut()) {
            trees.remove(tree);
            inventory.addWood(tree.getWoodAmount());
            message = "+" + tree.getWoodAmount() + " bois";
        } else {
            message = "Arbre frappe, vie: " + tree.getLife();
        }
    }

    public void interact(Player player) {
        float x = player.getCenterX();
        float y = player.getCenterY();
        PlacedEntity gate = construction.findNearGate(x, y);
        PlacedEntity building = construction.findNearBuilding(x, y);

        if (gate != null && (building == null
                || gate.distanceTo(x, y) <= building.distanceTo(x, y))) {
            gate.toggle();
            message = gate.isOpen() ? "Portail ouvert" : "Portail ferme";
            return;
        }

        if (building == null) {
            message = "Aucun objet a proximite";
            return;
        }

        int restored = Math.min(BUILDING_HEAL, MAX_PLAYER_HEALTH - player.getHealth());
        if (restored > 0) {
            player.heal(restored);
            message = "Entrepot: +" + restored + " vie";
        } else {
            message = "Vie deja au maximum";
        }
    }

    public String getMessage() {
        return message;
    }

    public String getNearestTarget(Player player) {
        float x = player.getCenterX();
        float y = player.getCenterY();
        String targetName = "AUCUNE";
        float nearestDistance = Float.MAX_VALUE;

        Tree tree = trees.findNearTree(x, y);
        if (tree != null) {
            nearestDistance = tree.distanceTo(x, y);
            targetName = "ARBRE";
        }

        float zombieDistance = zombies.distanceToNearest(
                player,
                player.getHeldItem().getRange()
        );
        if (zombieDistance < nearestDistance) {
            nearestDistance = zombieDistance;
            targetName = "ZOMBIE";
        }

        PlacedEntity gate = construction.findNearGate(x, y);
        if (gate != null && gate.distanceTo(x, y) < nearestDistance) {
            nearestDistance = gate.distanceTo(x, y);
            targetName = "PORTAIL";
        }

        PlacedEntity storage = construction.findNearBuilding(x, y);
        if (storage != null && storage.distanceTo(x, y) < nearestDistance) {
            targetName = "ENTREPOT";
        }

        return targetName;
    }
}
