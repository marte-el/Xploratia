package util.loot_tables.chests;

import HUD.ItemStack;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChestLootTable {

    List<LootPool> pools = new ArrayList<>();

    public ChestLootTable(String lootTableJsonName) {
        readJson(lootTableJsonName);
    }

    public void readJson(String fileName) {
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("loot_tables/chests/" + fileName + ".json");

        if (is == null) throw new IllegalStateException("File not found");

        try (InputStreamReader isr = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(isr).getAsJsonObject();

            for (JsonElement poolEl : root.getAsJsonArray("pools")) {
                JsonObject poolObj = poolEl.getAsJsonObject();

                JsonObject rollsObj = poolObj.getAsJsonObject("rolls");
                int minRolls = rollsObj.get("min").getAsInt();
                int maxRolls = rollsObj.get("max").getAsInt();

                List<LootEntry> entries = new ArrayList<>();
                for (JsonElement entryEl : poolObj.getAsJsonArray("entries")) {
                    JsonObject entryObj = entryEl.getAsJsonObject();
                    String itemOrTagName = entryObj.get("item_name").getAsString();
                    int weight = entryObj.get("weight").getAsInt();
                    int min = entryObj.get("min").getAsInt();
                    int max = entryObj.get("max").getAsInt();
                    entries.add(new LootEntry(itemOrTagName, weight, min, max));
                }

                pools.add(new LootPool(minRolls, maxRolls, entries));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ItemStack> generate(Random random) {
        List<ItemStack> result = new ArrayList<>();
        for (LootPool pool : pools) {
            int rolls = random.nextInt(pool.maxRolls - pool.minRolls + 1) + pool.minRolls;

            for (int i = 0; i < rolls; i++) {
                LootEntry chosen = weightedRandom(pool.entries, random);
                if (chosen != null && !chosen.isEmpty()) {
                    ItemStack stack = chosen.createStack(random);
                    result.add(stack);
                }
            }
        }
        return result;
    }

    protected LootEntry weightedRandom(List<LootEntry> entries, Random random) {
        int totalWeight = entries.stream().mapToInt(e -> e.weight).sum();
        int roll = random.nextInt(totalWeight);
        int accumulated = 0;
        for (LootEntry entry : entries) {
            accumulated += entry.weight;
            if (roll < accumulated) return entry;
        }
        return null;
    }

}
