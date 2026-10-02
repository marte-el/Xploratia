package util.loot_tables.chests;


import java.util.List;

public class LootPool {

    List<LootEntry> entries;
    protected int minRolls, maxRolls;

    public LootPool(int minRolls, int maxRolls, List<LootEntry> entries) {
        this.minRolls = minRolls;
        this.maxRolls = maxRolls;
        this.entries = entries;
    }

}
