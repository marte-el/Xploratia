package tiles.tags;

import java.util.ArrayList;
import java.util.List;

public class TileTags {

    public static List<TileTag> tileTags = new ArrayList<>();
    public static TileTag SPAWNABLE_ON = registerTag(new TileTag());
    public static TileTag SPAWNABLE_IN = registerTag(new TileTag());
    public static TileTag MODIFICATES_NEIGHBOR_FLUIDS = registerTag(new TileTag());
    public static TileTag REPLACEABLE = registerTag(new TileTag());
    public static TileTag FLUID = registerTag(new TileTag());
    public static TileTag NEEDS_STONE_TOOL = registerTag(new TileTag());
    public static TileTag NEEDS_IRON_TOOL = registerTag(new TileTag());
    public static TileTag NEEDS_UPDATE_ON_GENERATE = registerTag(new TileTag());
    public static TileTag UNBREAKABLE = registerTag(new TileTag());


    private static TileTag registerTag(TileTag newTag) {
        tileTags.add(newTag);
        return newTag;
    }
}
