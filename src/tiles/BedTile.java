package tiles;

import entity.EntityType;
import entity.player.Player;
import entity.player.SpawnPoint;
import entity.player.actions.TileBreakOnContext;
import org.jetbrains.annotations.Nullable;
import tiles.states.Property;
import tiles.states.TileStateContext;
import tiles.states.TileStatesProperties;
import tiles.states.models.TileModels;
import tiles.states.property_enums.FacingDir;

import javax.swing.*;
import java.awt.*;

public class BedTile extends Tile {

    public Property<FacingDir> FACING = TileStatesProperties.FACING;

    public BedTile() {
        super(TileBehavior.Properties.of().usable().hardness(10).L1Placeable().hasCollision());
        possibleStates.add(FACING);
    }

    @Override
    public void place(Player player, int tileX, int tileY, int layer, @Nullable TileStateContext stateContext, @Nullable TilePlaceContext placeContext, @Nullable EntityType entityType) {
        if (stateContext == null && placeContext != null) {
            stateContext = new TileStateContext(this);
            stateContext.setValue(FACING, placeContext.getFacingDirection());
        }
        player.getWorld().setTile(tileX, tileY, layer, this);
        player.getWorld().setMeta(tileX, tileY, layer, TileModels.BED.getMeta(stateContext));


    }

    @Override
    public void breakT(Player player, int tileX, int tileY, int layer) {
        super.breakT(player, tileX, tileY, layer);
        SpawnPoint toRemove = null;
        for (SpawnPoint sp : player.spawnPoints) {
            if (sp.x == tileX && sp.y == tileY) {
                toRemove = sp;
                break;
            }
        }
        player.spawnPoints.remove(toRemove);
    }

    @Override
    public void breakDropT(Player player, int tileX, int tileY, int layer, TileBreakOnContext ctx) {
        super.breakDropT(player, tileX, tileY, layer, ctx);
    }

    @Override
    public void use(Player player, int worldX, int worldY, int layer) {
        for (SpawnPoint sp : player.spawnPoints) {
            if (worldX == sp.x && worldY == sp.y) return;
        }


        String name = JOptionPane.showInputDialog(null, "Set the bed name: ", "New Bed", JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.isEmpty()) {
            name = "Bed " + player.spawnPoints.size();
        }
        SpawnPoint sp = new SpawnPoint(worldX, worldY, player, name);
        if (player.spawnPoints.size() >= 5) {
            player.spawnPointsPanel.openForReplace(sp);
        } else {
            player.spawnPoints.add(sp);
        }

    }
}
