package entity;

import HUD.ItemStack;
import world.World;

public enum EntityType {
    ZOMBIE_KING("zombie_king"),
    ZOMBIE("zombie"),
    ITEM("item"),
    SKELETON("skeleton"),
    SKELETON_KING("skeleton_king");

    public final String name;
    EntityType(String name) {
        this.name = name;
    }

    public static Entity getEntity(String name, World world) {
        return switch (name) {
            case "zombie_king" -> new ZombieKing(world);
            case "zombie" -> new Zombie(world);
            case "item" -> new ItemEntity(world, new ItemStack());
            case "skeleton" -> new Skeleton(world);
            case "skeleton_king" -> new SkeletonKing(world);
            default -> null;
        };
    }

    public static int getIntEntityType(EntityType type) {
        return switch (type) {
            case ZOMBIE -> 0;
            case ITEM -> 1;
            case SKELETON -> 2;
            case SKELETON_KING -> 3;
            case ZOMBIE_KING -> 4;
            default -> -1;
        };
    }

    public static EntityType getEntityType(int id) {
        return switch (id) {
            case 0 -> ZOMBIE;
            case 1 -> ITEM;
            case 2 -> SKELETON;
            case 3 -> SKELETON_KING;
            case 4 -> ZOMBIE_KING;
            default -> null;
        };
    }

    public static EntityType getEntityType(String name) {
        return switch (name) {
            case "zombie_king" -> ZOMBIE_KING;
            case "zombie" -> ZOMBIE;
            case "item" -> ITEM;
            case "skeleton" -> SKELETON;
            case "skeleton_king" -> SKELETON_KING;
            default -> null;
        };
    }

}
