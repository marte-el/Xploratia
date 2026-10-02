package items;

public enum ItemTypes {
    NO_CORRECT_TOOL,
    NanO,
    ITEM,
    TILE_ITEM,
    SPECIAL,
    SWORD(false, true),
    PICKAXE(true, false),
    SHOVEL(true, false),
    AXE(true, false),
    ARMOR,
    KNIFE(false, true),
    SCISSOR(true, false),
    ARROW,
    BOW,
    PORTAL;

    private final boolean isTool;
    private final boolean isWeapon;

    ItemTypes(boolean isTool, boolean isWeapon) {
        this.isTool = isTool;
        this.isWeapon = isWeapon;
    }

    ItemTypes() {
        this.isTool = false;
        this.isWeapon = false;
    }

    public boolean isWeapon() {
        return isWeapon;
    }

    public boolean isToolOrWeapon() {
        return isWeapon || isTool;
    }

    public boolean isTool() {
        return isTool;
    }
}