package lastoutpost.inventory;

/** Stocke les ressources du joueur. */
public final class ResourceInventory {

    private int wood;
    private int metal;

    public ResourceInventory(int wood, int metal) {
        this.wood = wood;
        this.metal = metal;
    }

    public int getWood() {
        return wood;
    }

    public int getMetal() {
        return metal;
    }

    public void addWood(int amount) {
        wood += amount;
    }

    public void addMetal(int amount) {
        metal += amount;
    }

    public boolean canBuy(int woodCost, int metalCost) {
        return wood >= woodCost && metal >= metalCost;
    }

    public void buy(int woodCost, int metalCost) {
        wood -= woodCost;
        metal -= metalCost;
    }

    public void refund(int woodCost, int metalCost) {
        wood += woodCost;
        metal += metalCost;
    }
}
