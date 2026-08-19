package items.tags;

import items.Items;

public class ItemTagsProvider {
    public static void init() {
        ItemTags.LOGS.addItem(Items.OAK_LOG, Items.SPRUCE_LOG, Items.BIRCH_LOG);
        ItemTags.PLANKS.addItem(Items.OAK_PLANKS, Items.BIRCH_PLANKS, Items.SPRUCE_PLANKS);
        ItemTags.WOODEN.addItem(Items.WOODEN_AXE, Items.WOODEN_PICKAXE, Items.WOODEN_SWORD, Items.WOODEN_KNIFE);
        ItemTags.STONE.addItem(Items.STONE_PICKAXE, Items.STONE_SWORD, Items.STONE_AXE, Items.STONE_KNIFE);
        ItemTags.IRON.addItem(Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SWORD, Items.IRON_KNIFE);
        ItemTags.SWORD.addItem(Items.STONE_SWORD, Items.WOODEN_SWORD, Items.IRON_SWORD);
        ItemTags.PICKAXE.addItem(Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.WOODEN_PICKAXE);
        ItemTags.AXE.addItem(Items.STONE_AXE, Items.IRON_AXE, Items.WOODEN_AXE);
        ItemTags.KNIFE.addItem(Items.STONE_KNIFE, Items.IRON_KNIFE, Items.WOODEN_KNIFE);
        ItemTags.HAS_COOLDOWN.addItem(Items.STONE_SWORD, Items.WOODEN_SWORD, Items.IRON_SWORD, Items.WOODEN_KNIFE, Items.STONE_KNIFE, Items.IRON_KNIFE);
    }
}