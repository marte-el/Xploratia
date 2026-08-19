package entity;

import HUD.ItemStack;
import world.World;

public enum EntityType {
    ZOMBIE("zombie"),
    ITEM("item"),
    SKELETON("skeleton");

    public final String name;
    EntityType(String name) {
        this.name = name;
    }

    public static Entity getEntity(String name, World world) {
        return switch (name) {
            case "zombie" -> new Zombie(world);
            case "item" -> new ItemEntity(world, new ItemStack());
            case "skeleton" -> new Skeleton(world);
            default -> null;
        };
    }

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
