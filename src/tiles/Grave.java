package tiles;

import entity.EntityType;
import entity.player.Player;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import org.jetbrains.annotations.Nullable;
import tiles.states.TileStateContext;
import tiles.tile_entities.GraveTileEntity;

public class Grave extends Tile {

    public Grave() {
        super(TileBehavior.Properties.of().L1Placeable().usable().hardness(-1).correctTool(ItemTypes.NO_CORRECT_TOOL));
    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {
        player.getWorld().setTile(tileX, tileY, layer, this);
        player.getWorld().addTileEntity(new GraveTileEntity(tileX, tileY, layer, player));
    }
    @Override
    public void breakT(Player player, int tileX, int tileY, int layer) {
    }

    @Override
    public void breakDropT(Player player, int tileX, int tileY, int layer, TileBreakOnContext ctx) {
    }

    @Override
    public void use(Player player, int worldX, int worldY, int layer) {
        player.getWorld().getChunkIn(worldX, worldY).tileEntityManager.getTileEntityAt(worldX, worldY, layer).use(player.getWorld());
    }


}
