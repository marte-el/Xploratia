package items.tags;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ItemTags {
    public static List<ItemTag> itemTags = new ArrayList<>();
    public static ItemTag LOGS = registerTag(new ItemTag("logs"));
    public static ItemTag PLANKS = registerTag(new ItemTag("planks"));
    public static ItemTag WOODEN = registerTag(new ItemTag("wooden"));
    public static ItemTag STONE = registerTag(new ItemTag("stone"));
    public static ItemTag IRON = registerTag(new ItemTag("iron"));
    public static ItemTag SWORD = registerTag(new ItemTag("sword"));
    public static ItemTag PICKAXE = registerTag(new ItemTag("pickaxe"));
    public static ItemTag AXE = registerTag(new ItemTag("axe"));
    public static ItemTag KNIFE = registerTag(new ItemTag("knife"));
    public static ItemTag HAS_COOLDOWN = registerTag(new ItemTag("has_cooldown"));


    private static ItemTag registerTag(ItemTag newTag) {
        itemTags.add(newTag);
        return newTag;
    }

    public static ItemTag getByName(String name) {
        for (ItemTag tag : itemTags) {
            if (Objects.equals(tag.name, name)) {
                return tag;
            }
        }
        return null;
    }
}
