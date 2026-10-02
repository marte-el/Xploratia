package util.loot_tables.chests;

import java.util.Objects;

public enum ChestLootTableTypes {
    SIMPLE_DUNGEON_1("simple_dungeon_1"),
    SIMPLE_DUNGEON_2("simple_dungeon_2"),
    SIMPLE_DUNGEON_3("simple_dungeon_3"),
    SHACK_1("shack_1"),
    SHACK_2("shack_2"),
    RED_FORTRESS_1("red_fortress_1"),
    RED_FORTRESS_2("red_fortress_2"),
    RED_FORTRESS_FINAL_ROOM("red_fortress_final_room");

    public final String name;
    public final int id;

    ChestLootTableTypes(String name) {
        this.name = name;
        this.id = this.ordinal();
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public static ChestLootTableTypes get(int id) {
        for (ChestLootTableTypes dt : ChestLootTableTypes.values()) {
            if (dt.id == id) return dt;
        }
        return null;
    }

    public static ChestLootTableTypes get(String name) {
        for (ChestLootTableTypes dt : ChestLootTableTypes.values()) {
            if (Objects.equals(dt.name, name)) return dt;
        }
        return null;
    }

    public static String getName(int id) {
        ChestLootTableTypes type = get(id);
        return type != null ? type.name : null;
    }

    public static int getId(String name) {
        ChestLootTableTypes type = get(name);
        return type != null ? type.id : -1;
    }

}
