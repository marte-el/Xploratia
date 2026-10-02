package tiles;

import entity.EntityType;
import entity.player.Player;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import main.CollisionChecker;
import org.jetbrains.annotations.Nullable;
import tiles.states.TileStateContext;
import util.Math2;
import world.World;

public class PortalTile extends Tile {



    public PortalTile() {
        super(new TileBehavior.Properties().L1Placeable().hardness(-1).correctTool(ItemTypes.NO_CORRECT_TOOL));

    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {
        super.place(player, tileX, tileY, layer, new TileStateContext(this), placeContext, entityType);
    }

    @Override
    public void breakT(Player player, int tileX, int tileY, int layer) {
        super.breakT(player, tileX, tileY, layer);

    }

    @Override
    public void breakDropT(Player player, int tileX, int tileY, int layer, TileBreakOnContext ctx) {
        breakT(player, tileX, tileY, layer);
    }

    @Override
    public void update(World wld, int tileX, int tileY, int layer) {
        if (wld.getPlayer().distanceToSq(tileX, tileY) <= 2) {
            if (CollisionChecker.intersects(wld.getPlayer(), Math2.getWorldBased(tileX), Math2.getWorldBased(tileY))) {
                // Enter dimension
            }
        }
    }
}
