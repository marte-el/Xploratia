package tiles.tags;

import tiles.Tiles;

public class TileTagsProvider {
    public static void init(){
        TileTags.SPAWNABLE_ON.addTile(Tiles.GRASS, Tiles.BRICKS, Tiles.STONE, Tiles.BIRCH_PLANKS, Tiles.OAK_PLANKS, Tiles.SPRUCE_PLANKS, Tiles.RED_BRICKS);
        TileTags.SPAWNABLE_IN.addTile(Tiles.AIR, Tiles.STRUCTURE_VOID);
        TileTags.MODIFICATES_NEIGHBOR_FLUIDS.addTile(Tiles.GRASS, Tiles.BLUE_GRASS);
        TileTags.REPLACEABLE.addTile(Tiles.WATER);
        TileTags.FLUID.addTile(Tiles.WATER, Tiles.AIR);
        TileTags.NEEDS_UPDATE_ON_GENERATE.addTile(Tiles.WATER, Tiles.AIR);
        TileTags.UNBREAKABLE.addTile(Tiles.GRAVE, Tiles.WATER);
    }
}
