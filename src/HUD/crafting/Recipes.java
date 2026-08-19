package HUD.crafting;

import items.Item;
import items.Items;
import main.Registry;

public class Recipes {
    public static CraftingRecipe OAK_PLANKS;
    public static CraftingRecipe BIRCH_PLANKS;
    public static CraftingRecipe SPRUCE_PLANKS;
    public static CraftingRecipe STICK;
    public static CraftingRecipe PLANT_FIBER;
    public static CraftingRecipe ROPE;
    public static CraftingRecipe WOODEN_SWORD;
    public static CraftingRecipe WOODEN_PICKAXE;
    public static CraftingRecipe STONE_SWORD;
    public static CraftingRecipe STONE_PICKAXE;
    public static CraftingRecipe WOODEN_AXE;
    public static CraftingRecipe STONE_AXE;
    public static CraftingRecipe WOODEN_KNIFE;
    public static CraftingRecipe STONE_KNIFE;
    public static CraftingRecipe CHEST;

    public static void init() {
        OAK_PLANKS = register(Items.OAK_PLANKS);
        BIRCH_PLANKS = register(Items.BIRCH_PLANKS);
        SPRUCE_PLANKS = register(Items.SPRUCE_PLANKS);
        STICK = register(Items.STICK);
        PLANT_FIBER = register(Items.PLANT_FIBER);
        ROPE = register(Items.ROPE);

        WOODEN_SWORD = register(Items.WOODEN_SWORD);
        WOODEN_PICKAXE = register(Items.WOODEN_PICKAXE);
        WOODEN_AXE = register(Items.WOODEN_AXE);
        WOODEN_KNIFE = register(Items.WOODEN_KNIFE);
        STONE_SWORD = register(Items.STONE_SWORD);
        STONE_PICKAXE = register(Items.STONE_PICKAXE);
        STONE_AXE = register(Items.STONE_AXE);
        STONE_KNIFE = register(Items.STONE_KNIFE);
        CHEST = register(Items.CHEST);

    }


    public static CraftingRecipe register(Item recipeItem) {
        System.out.println("registered " + recipeItem.name);
        return Registry.registerCraftingRecipe(recipeItem);
    }

    public static CraftingRecipe get(Item item) {
        return Registry.getCraftingRecipe(item);
    }

}
