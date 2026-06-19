package items;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ItemTags {
    public static List<ItemTag> itemTags = new ArrayList<>();
    public static ItemTag LOGS = registerTag(new ItemTag("logs"));
    public static ItemTag PLANKS = registerTag(new ItemTag("planks"));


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
