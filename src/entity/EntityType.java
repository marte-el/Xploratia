package entity;

public enum EntityType {
    ZOMBIE,
    ITEM;

    public static int getIntEntityType(EntityType type) {
        return switch (type) {
            case ZOMBIE -> 0;
            case ITEM -> 1;
            default -> -1;
        };
    }

    public static EntityType getEntityType(int id) {
        return switch (id) {
            case 0 -> ZOMBIE;
            case 1 -> ITEM;
            default -> null;
        };
    }

    public static EntityType getEntityType(String name) {
        return switch (name) {
            case "zombie" -> ZOMBIE;
            case "item" -> ITEM;
            default -> null;
        };
    }

}
