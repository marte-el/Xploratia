package items;


public class ItemTagsProvider {
    public static void init(){
        ItemTags.LOGS.addItem(Items.OAK_LOG, Items.SPRUCE_LOG, Items.BIRCH_LOG);
        ItemTags.PLANKS.addItem(Items.OAK_PLANKS, Items.BIRCH_PLANKS, Items.SPRUCE_PLANKS);
    }
}
