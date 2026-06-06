package tiles;

import entity.player.Player;
import main.GamePanel;
import tiles.states.property_enums.FacingDir;
import util.Quadrant;

import java.awt.*;

public class TilePlaceContext {

    Player player;
    Point worldClickPoint;
    int distInPix, dist;
    Point posInTile = new Point();
    int dX, dY;

    public TilePlaceContext(Point worldClickPoint, Player player) {
        this.player = player;
        this.worldClickPoint = worldClickPoint;
    }

    public FacingDir getFacingDirection() {
        dX = worldClickPoint.x - player.worldX;
        dY = worldClickPoint.y - player.worldY;
        if (Math.abs(dX) >= Math.abs(dY)) {
            return dX >= 0 ? FacingDir.EAST : FacingDir.WEST;
        } else {
            return dY >= 0 ? FacingDir.SOUTH : FacingDir.NORTH;
        }
    }

    public Quadrant getTileQuadrant() {
        posInTile.x = Math.floorMod(worldClickPoint.x, GamePanel.tileSize);
        posInTile.y = Math.floorMod(worldClickPoint.y, GamePanel.tileSize);
        if (posInTile.x >= GamePanel.tileSize/2) return posInTile.y <= GamePanel.tileSize/2 ? Quadrant.FIRST : Quadrant.FOURTH;
        else return posInTile.y <= GamePanel.tileSize/2 ? Quadrant.SECOND : Quadrant.THIRD;
    }

    public int getDistInPix() {
        dX = worldClickPoint.x - player.worldX;
        dY = worldClickPoint.y - player.worldY;
        distInPix = (int) Math.round(Math.sqrt(dX * dX + dY * dY));
        return distInPix;
    }

    public int getDist() {
        dist = Math.floorDiv(distInPix, GamePanel.tileSize);
        return dist;
    }
}
