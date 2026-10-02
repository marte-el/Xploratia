package util.loot_tables.tiles;

import HUD.ItemStack;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import items.ToolAndWeaponsLevels;
import main.Registry;
import tiles.Tile;
import util.loot_tables.chests.DropEntry;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TileDropTable <T extends Tile> {

    List<DropEntry> drops = new ArrayList<>();
    T tile;

    public TileDropTable(T tile, String fileName) {
        this.tile = tile;
        readJson(fileName);
    }

    public TileDropTable(T tile) {
        this.tile = tile;
        Drop dropDef = new Drop(Registry.getItem(Registry.getTileName(tile)), 1, 1);
        List<Drop> dropDefList = new ArrayList<>();
        dropDefList.add(dropDef);
        DropEntry defaultD = new DropEntry(dropDefList, ItemTypes.NO_CORRECT_TOOL, ToolAndWeaponsLevels.NAT);
        this.drops.add(defaultD);
    }
    public TileDropTable(T tile, Tile dropTile) {
        this.tile = tile;
        Drop dropDef = new Drop(Registry.getItem(Registry.getTileName(dropTile)), 1, 1);
        List<Drop> dropDefList = new ArrayList<>();
        dropDefList.add(dropDef);
        DropEntry defaultD = new DropEntry(dropDefList, ItemTypes.NO_CORRECT_TOOL, ToolAndWeaponsLevels.NAT);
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
                List<Drop> dropsList = new ArrayList<>();
                for (JsonElement dropEl : entryObj.getAsJsonArray("drops")) {
                    JsonObject dropObj = dropEl.getAsJsonObject();
                    String itemName = dropObj.get("item").getAsString();
                    JsonObject count = dropObj.getAsJsonObject("count");
                    int min = count.get("min").getAsInt();
                    int max = count.get("max").getAsInt();

                    dropsList.add(new Drop(Registry.getItem(itemName), min, max));

                }
                drops.add(new DropEntry(dropsList, tool, level));

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ItemStack> getDrop(TileBreakOnContext ctx) {
        List<ItemStack> result = new ArrayList<>();
        if (this.drops.isEmpty()) {
            result.add(new ItemStack());
            return result;
        }
        ItemTypes tool = ctx.hasTool() ? ctx.getItemType() : ItemTypes.NO_CORRECT_TOOL;
        ToolAndWeaponsLevels level = ctx.hasTool() ? ctx.getToolOrWeaponLevel() : ToolAndWeaponsLevels.NAT;
        List<DropEntry> entryList = this.drops.stream().filter(drop1 -> drop1.tool == tool && level.isGreaterOrEqualThan(drop1.level)).toList();
        DropEntry entry = null;
        if (!entryList.isEmpty()) entry = entryList.getFirst();
        if (entry == null) {
            entry = this.drops.stream().filter(drop -> drop.tool != tool).toList().getFirst();
        }
        for (Drop d : entry.drops) {
            result.add(new ItemStack(d.item, d.getRandomAmount(new Random())));
        }

        return result;
    }
}
