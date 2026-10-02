package util.loot_tables.chests;

import main.Registry;

public class ChestLootTables {

    public static ChestLootTable SIMPLE_DUNGEON_1 = create(ChestLootTableTypes.SIMPLE_DUNGEON_1);
    public static ChestLootTable SIMPLE_DUNGEON_2 = create(ChestLootTableTypes.SIMPLE_DUNGEON_2);
    //public static ChestLootTable SIMPLE_DUNGEON_3 = create(ChestLootTableTypes.SIMPLE_DUNGEON_3);
    public static ChestLootTable SHACK_1 = create(ChestLootTableTypes.SHACK_1);
    public static ChestLootTable SHACK_2 = create(ChestLootTableTypes.SHACK_2);
    public static ChestLootTable RED_FORTRESS_1 = create(ChestLootTableTypes.RED_FORTRESS_1);
    public static ChestLootTable RED_FORTRESS_2 = create(ChestLootTableTypes.RED_FORTRESS_2);
    public static ChestLootTable RED_FORTRESS_FINAL_ROOM = create(ChestLootTableTypes.RED_FORTRESS_FINAL_ROOM);

    private static ChestLootTable create(ChestLootTableTypes type) {
        String name = type.name;
        return Registry.registerChestLootTable(type, new ChestLootTable(name));
    }



}
