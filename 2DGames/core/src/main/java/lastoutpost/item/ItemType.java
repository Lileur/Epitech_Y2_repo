package lastoutpost.item;

/** Objets simples que le joueur peut tenir. */
public enum ItemType {
    EMPTY("Mains vides", 0, 0f),
    AXE("Hache", 1, 42f),
    HAMMER("Marteau", 2, 36f);

    private final String name;
    private final int damage;
    private final float range;

    ItemType(String name, int damage, float range) {
        this.name = name;
        this.damage = damage;
        this.range = range;
    }

    public String getName() {
        return name;
    }

    public boolean canAttack() {
        return damage > 0;
    }

    public int getDamage() {
        return damage;
    }

    public float getRange() {
        return range;
    }

    public ItemType next() {
        ItemType[] items = values();
        return items[(ordinal() + 1) % items.length];
    }
}
