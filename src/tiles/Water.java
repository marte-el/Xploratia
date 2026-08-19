package tiles;

import tiles.states.EnumProperty;
import tiles.states.models.TileModels;
import tiles.states.property_enums.FluidsNeighbors;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.tags.TileTags;
import world.World;


public class Water extends Tile {
    public static EnumProperty<FluidsNeighbors> NORTH = TileStatesProperties.NORTH;
    public static EnumProperty<FluidsNeighbors> EAST = TileStatesProperties.EAST;
    public static EnumProperty<FluidsNeighbors> SOUTH = TileStatesProperties.SOUTH;
    public static EnumProperty<FluidsNeighbors> WEST = TileStatesProperties.WEST;
    public static EnumProperty<FluidsNeighbors> NORTH_EAST = TileStatesProperties.NORTH_EAST;
    public static EnumProperty<FluidsNeighbors> NORTH_WEST = TileStatesProperties.NORTH_WEST;
    public static EnumProperty<FluidsNeighbors> SOUTH_EAST = TileStatesProperties.SOUTH_EAST;
    public static EnumProperty<FluidsNeighbors> SOUTH_WEST = TileStatesProperties.SOUTH_WEST;
    @SuppressWarnings("unchecked")
    public static EnumProperty<FluidsNeighbors>[] directions = new EnumProperty[8];

    public Water(TileBehavior.Properties tileBehavior) {
        super(tileBehavior);
        possibleStates.add(NORTH_WEST);
        possibleStates.add(NORTH);
        possibleStates.add(NORTH_EAST);
        possibleStates.add(WEST);
        possibleStates.add(EAST);
        possibleStates.add(SOUTH_WEST);
        possibleStates.add(SOUTH);
        possibleStates.add(SOUTH_EAST);
        directions[0] = NORTH_WEST;
        directions[1] = NORTH;
        directions[2] = NORTH_EAST;
        directions[3] = WEST;
        directions[4] = EAST;
        directions[5] = SOUTH_WEST;
        directions[6] = SOUTH;
        directions[7] = SOUTH_EAST;

    }

    private TileStateContext getDefaultState() {
        TileStateContext defaultState = new TileStateContext(this);
        defaultState.setAllBool(false);
        return defaultState;
    }
    @Override
    public <T extends Tile> void update(World wld, int tileX, int tileY, int layer) {
        int firstX = tileX - 1;
        int firstY = tileY - 1;
        if (wld.getChunkIn(tileX, tileY) == null) return;
        int initialMeta = wld.getTileMeta(tileX, tileY, layer);
        TileStateContext newCtx = new TileStateContext(this);
        int n = 0;
        for (int i = 0; i < 9; i++) {
            if (i==4) i++;
            int x = firstX + (i%3);
            int y = (int) (firstY + Math.floor((double) i /3));
            if (wld.getChunkIn(x, y) == null) {
                newCtx.setValue(directions[n], FluidsNeighbors.NULL);
                n++;
                continue;
            }
            T tile = wld.getTile(x, y, layer);
            if (tile.hasTag(TileTags.MODIFICATES_NEIGHBOR_FLUIDS)) {
                newCtx.setValue(directions[n], FluidsNeighbors.getFromInstance(tile));
            } else newCtx.setValue(directions[n], FluidsNeighbors.NULL);
            n++;
        }
        wld.setMeta(tileX, tileY, layer, TileModels.WATER.getMeta(newCtx));
        int finalMeta = wld.getTileMeta(tileX, tileY, layer);
        if (initialMeta != finalMeta) wld.updateNeighbors(tileX, tileY, layer);
    }
}
