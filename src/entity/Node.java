package entity;

import main.GamePanel;
import tiles.Tiles;

public class Node {

    GamePanel gp;
    public Node parent;
    public boolean open;
    public boolean solid;
    public boolean start;
    public boolean goal;
    public boolean checked;
    public int costG;
    int costH;
    public int costF;
    public int worldX;
    public int worldY;



    public Node(GamePanel gp) {
        this.gp = gp;


    }

    /*public void setNodeCost(int startX, int startY, int goalX, int goalY) {
        if (!start && !goal) {

            costG = Math.abs(worldX - startX) + Math.abs(worldY - startY);
            costH = Math.abs(worldX - goalX) + Math.abs(worldY - goalY);
            costF = costG + costH;
        } else System.out.println("Es el goal / start node");
    }*/
    public void setNodeCost(int startX, int startY, int goalX, int goalY) {

        int dxStart = Math.abs(worldX - startX);
        int dyStart = Math.abs(worldY - startY);

        int dxGoal = Math.abs(worldX - goalX);
        int dyGoal = Math.abs(worldY - goalY);
        // G cost (from start) → octile
        costG = 10 * (dxStart + dyStart)
                + (14 - 2 * 10) * Math.min(dxStart, dyStart);
        if (gp.world.getTile(worldX, worldY, 0) == Tiles.WATER) costG += 64;

        // H cost (from goal) → octile
        costH = 10 * (dxGoal + dyGoal)
                + (14 - 2 * 10) * Math.min(dxGoal, dyGoal);

        costF = costG + costH;

    }

}
