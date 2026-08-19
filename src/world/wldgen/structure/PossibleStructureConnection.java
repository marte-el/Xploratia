package world.wldgen.structure;

import tiles.Tile;
import tiles.states.property_enums.FacingDir;

import java.awt.*;

public class PossibleStructureConnection {

    Point offset;
    int connectionWidth;
    ConnectionType type;
    FacingDir facing;
    boolean isEntrance = false;
    boolean isExit = false;
    Tile fillTile;
    boolean hasToFill, isConnected = false;

    public PossibleStructureConnection(int offsetX, int offsetY, int connectionWidth, FacingDir facing, ConnectionType type, Tile fillTile) {
        offset = new Point();
        this.offset.x = offsetX;
        this.offset.y = offsetY;
        this.connectionWidth = connectionWidth;

        this.facing = facing;
        this.type = type;
        this.fillTile = fillTile;
    }

    public Point getOffset() {
        return offset;
    }

    public void setHasToFill() {
        this.hasToFill = true;
    }
    public void setHasToFill(boolean n) {
        this.hasToFill = n;
    }

    public boolean hasToFill() {
        return hasToFill;
    }
    public void setIsConnected() {
        this.isConnected = true;
    }
    public void setIsConnected(boolean n) {
        this.isConnected = n;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public PossibleStructureConnection copy() {
        PossibleStructureConnection copy = new PossibleStructureConnection(offset.x, offset.y, connectionWidth, facing, type, fillTile);
        if (isEntrance) copy.setEntrance();
        if (isExit) copy.setExit();
        return copy;
    }

    public PossibleStructureConnection setBoth(boolean n) {
        isEntrance = n;
        isExit = n;
        return this;
    }
    public PossibleStructureConnection setEntrance(boolean n) {
        isEntrance = n;
        return this;
    }
    public PossibleStructureConnection setExit(boolean n) {
        isExit = n;
        return this;
    }

    public PossibleStructureConnection setBoth() {
        isEntrance = true;
        isExit = true;
        return this;
    }
    public PossibleStructureConnection setEntrance() {
        isEntrance = true;
        return this;
    }
    public PossibleStructureConnection setExit() {
        isExit = true;
        return this;
    }
    public boolean isBoth() {
        return isEntrance && isExit;
    }
    public boolean isEntrance() {
        return isEntrance;
    }
    public boolean isExit() {
        return isExit;
    }

    public int getWidth() {
        return connectionWidth;
    }
}
