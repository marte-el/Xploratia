package tiles;

import HUD.ItemStack;
import entity.EntityType;
import entity.player.Player;
import entity.player.actions.TileBreakOnContext;
import items.ItemTypes;
import items.Tool;
import main.GamePanel;
import org.jetbrains.annotations.Nullable;
import tiles.states.Property;
import tiles.states.TileStateContext;
import tiles.tags.TileTag;
import util.loot_tables.tiles.TileDropTable;
import util.loot_tables.tiles.TileDropTables;
import world.World;

import java.util.ArrayList;
import java.util.List;


public class Tile {
    public boolean collision;
    public boolean usable;
    public boolean L0Placeable;
    public boolean L1Placeable;
    public boolean dynamic;
    public float hardness;
    public ItemTypes correctTool;
    public List<Property<?>> possibleStates = new ArrayList<>();

    public Tile(TileBehavior.Properties tileBehavior) {
        this.collision = tileBehavior.hasCollision;
        this.usable = tileBehavior.usable;
        this.dynamic = tileBehavior.dynamic;
        this.L0Placeable = tileBehavior.L0Placeable;
        this.L1Placeable = tileBehavior.L1Placeable;
        this.hardness = tileBehavior.hardness;
        this.correctTool = tileBehavior.correctTool;
    }

    public void use(Player player, int worldX, int worldY, int layer){}
    public final boolean hasTag(TileTag tag) {
        return tag.hasTile(this);
    }
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType){
        player.getWorld().setTile(tileX, tileY, layer, this);
    }

    public void breakT(Player player, int tileX, int tileY, int layer) {
        player.getWorld().removeTile(tileX, tileY, layer);
    }
    public void breakDropT(Player player, int tileX, int tileY, int layer, TileBreakOnContext ctx) {
        breakT(player, tileX, tileY, layer);
        for (ItemStack stack : getDrop(ctx)) {
            player.give(stack);
        }
    }

    public <T extends Tile> void update(World wld, int tileX, int tileY, int layer) {}

    @SuppressWarnings("unchecked")
    public <T extends Tile> List<ItemStack> getDrop(TileBreakOnContext ctx) {
        TileDropTable<T> dt = (TileDropTable<T>) TileDropTables.get(this);
        return dt.getDrop(ctx);
    }

    public float getBreakingTime() {
        return this.hardness * GamePanel.hardnessMultiplier;
    }

    public float getBreakingTime(Tool tool) {
        return this.hardness * GamePanel.hardnessMultiplier / tool.getBreakingBoost();
    }
}
