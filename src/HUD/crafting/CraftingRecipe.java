package HUD.crafting;

import HUD.Inventory;
import HUD.ItemStack;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import items.Item;
import main.Registry;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CraftingRecipe {

    List<CraftingPossibility> possibilities = new ArrayList<>();
    Item result;

    public CraftingRecipe(String resultItemName) {
        readJson(resultItemName);
    }

    public void readJson(String fileName) {
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("recipes/" + fileName + ".json");

        if (is == null) throw new IllegalStateException("File not found: " + fileName);

        try (InputStreamReader isr = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(isr).getAsJsonObject();

            for (JsonElement possibility : root.getAsJsonArray("possibilities")) {
                JsonObject possibilityObj = possibility.getAsJsonObject();
                List<CraftingResource> stacks = new ArrayList<>();
                int resultAmount = possibilityObj.get("result_amount").getAsInt();
                for (JsonElement itemsRequired : possibilityObj.getAsJsonArray("items_required")) {
                    JsonObject itemsRequiredObj = itemsRequired.getAsJsonObject();
                    String itemName = itemsRequiredObj.get("item").getAsString();
                    int amount = itemsRequiredObj.get("amount").getAsInt();
                    stacks.add(new CraftingResource(itemName, amount));
                }
                possibilities.add(new CraftingPossibility(stacks, resultAmount));
            }
            result = Registry.getItem(fileName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public boolean canCraft(Inventory inv) {
        for (CraftingPossibility possibility : possibilities) {
            if (possibility.isCraftable(inv)) return true;
        }
        return false;
    }


}
