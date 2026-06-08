package util.loot_tables;

import HUD.ItemStack;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import items.ToolAndWeaponsLevels;
import main.Registry;
import tiles.Tile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TileDropTable <T extends Tile> {

    List<Drop> drops = new ArrayList<>();
    T tile;

    public TileDropTable(T tile, String fileName) {
        this.tile = tile;
        readJson(fileName);
    }

    public TileDropTable(T tile) {
        this.tile = tile;
        Drop defaultD = new Drop(Registry.getItem(Registry.getTileName(tile)), 1, 1, 1, ItemTypes.NO_CORRECT_TOOL, ToolAndWeaponsLevels.NAT);
        this.drops.add(defaultD);
    }

    public TileDropTable() {
    }

    public void readJson(String fileName) {
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("loot_tables/tiles/" + fileName + ".json");

        if (is == null) throw new IllegalStateException("File not found: " + fileName);

        try (InputStreamReader isr = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(isr).getAsJsonObject();

            for (JsonElement entryEl : root.getAsJsonArray("entries")) {
                JsonObject entryObj = entryEl.getAsJsonObject();
                String toolName = entryObj.get("tool").getAsString();
                ItemTypes tool = switch (toolName) {
                    case "axe" -> ItemTypes.AXE;
                    case "pickaxe" -> ItemTypes.PICKAXE;
                    case "shovel" -> ItemTypes.SHOVEL;
                    default -> ItemTypes.NO_CORRECT_TOOL;
                };
                int levelInt = entryObj.get("level").getAsInt();
                ToolAndWeaponsLevels level = ToolAndWeaponsLevels.values()[levelInt];
                String itemName = entryObj.get("item").getAsString();
                int weight = entryObj.get("weight").getAsInt();
                JsonObject count = entryObj.getAsJsonObject("count");
                int min = count.get("min").getAsInt();
                int max = count.get("max").getAsInt();
                drops.add(new Drop(Registry.getItem(itemName), min, max, weight, tool, level));

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public ItemStack getRandomDrop(TileBreakOnContext ctx) {
        if (this.drops.isEmpty()) return new ItemStack();
        ItemTypes tool = ctx.hasTool() ? ctx.getItemType() : ItemTypes.NO_CORRECT_TOOL;
        ToolAndWeaponsLevels level = ctx.hasTool() ? ctx.getToolOrWeaponLevel() : ToolAndWeaponsLevels.NAT;
        List<Drop> drops = this.drops.stream().filter(drop1 -> drop1.tool == tool && level.isGreaterOrEqualThan(drop1.level)).toList();
        if (drops.isEmpty()) {
            drops = this.drops.stream().filter(drop -> drop.tool == ItemTypes.NO_CORRECT_TOOL).toList();
        }
        int totalWeight = drops.stream().mapToInt(d -> d.weight).sum();
        int roll = new Random().nextInt(totalWeight);
        int accumulated = 0;
        Drop chosen = null;
        for (Drop d : drops) {
            accumulated += d.weight;
            if (roll < accumulated) { chosen = d; break; }
        }

        return new ItemStack(chosen.item, chosen.getRandomAmount(new Random()));
    }
}
