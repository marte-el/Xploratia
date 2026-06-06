package entity;

import world.Chunk;
import world.Node;
import world.World;

import java.util.ArrayList;

public class PathFinder {

    World world;
    Node[][] loadedNodes;
    Chunk fchunk;
    int dx;
    int dy;
    Node startNode, goalNode, currentNode;
    int step = 0;
    public ArrayList<Node> path = new ArrayList<>();

    ArrayList<Node> openedNodes = new ArrayList<>();
    ArrayList<Node> checkedNodes = new ArrayList<>();
    boolean goalReached = false;

    public PathFinder(World world) {
        this.world = world;
        loadNodes();

    }

    public void findPath(int startX, int startY, int goalX, int goalY) {

        loadNodes();

        goalReached = false;
        step = 0;
        path.clear();
        openedNodes.clear();
        checkedNodes.clear();

        for (Node[] row : loadedNodes) {
            for (Node n : row) {
                if (n == null) continue;
                n.open = false;
                n.checked = false;
                n.parent = null;
                n.start = false;
                n.goal = false;
            }
        }

        setStartNode(startX, startY);
        setGoalNode(goalX, goalY);
        setNodesCost();
        search();
    }


    public void setGoalNode(int tileX, int tileY) {
        if (goalNode != null) goalNode.goal = false;
        loadedNodes[tileX - fchunk.chunkX * fchunk.width][tileY - fchunk.chunkY * fchunk.height].goal = true;
        goalNode = loadedNodes[tileX - fchunk.chunkX * fchunk.width][tileY - fchunk.chunkY * fchunk.height];
    }

    public void setStartNode(int tileX, int tileY) {
        if (startNode != null) startNode.start = false;
        loadedNodes[tileX - fchunk.chunkX * fchunk.width][tileY - fchunk.chunkY * fchunk.height].start = true;
        startNode = loadedNodes[tileX - fchunk.chunkX * fchunk.width][tileY - fchunk.chunkY * fchunk.height];
        currentNode = startNode;
    }

    public void search() {
        while (!goalReached && step < 500) {
            int x = currentNode.worldX - fchunk.chunkX * fchunk.width;
            int y = currentNode.worldY - fchunk.chunkY * fchunk.height;
            currentNode.checked = true;
            checkedNodes.add(currentNode);
            openedNodes.remove(currentNode);
            // sides
            if (y > 0) openNode(loadedNodes[x][y - 1]);
            if (y < loadedNodes[0].length - 1) openNode(loadedNodes[x][y + 1]);
            if (x > 0) openNode(loadedNodes[x - 1][y]);
            if (x < loadedNodes.length - 1) openNode(loadedNodes[x + 1][y]);
            // diagonals
            if (x > 0 && y > 0)
                openNode(loadedNodes[x - 1][y - 1]);
            if (x < loadedNodes.length - 1 && y > 0)
                openNode(loadedNodes[x + 1][y - 1]);
            if (x > 0 && y < loadedNodes[0].length - 1)
                openNode(loadedNodes[x - 1][y + 1]);
            if (x < loadedNodes.length - 1 && y < loadedNodes[0].length - 1)
                openNode(loadedNodes[x + 1][y + 1]);


            int bestNodeIndex = 0;
            int bestNodeFCost = 999;

            for (int i = 0; i < openedNodes.size(); i++) {
                if (openedNodes.get(i).costF < bestNodeFCost) {
                    bestNodeIndex = i;
                    bestNodeFCost = openedNodes.get(i).costF;
                } else if (openedNodes.get(i).costF == bestNodeFCost) {
                    if (openedNodes.get(i).costG < openedNodes.get(bestNodeIndex).costG) {
                        bestNodeIndex = i;
                    }
                }
            }
            currentNode = openedNodes.get(bestNodeIndex);

            if (currentNode == goalNode) {
                goalReached = true;
                trackThePath();
                step = 0;
            } else step++;
        }
    }

    private void setNodesCost() {
        for (int y = 0; y < loadedNodes[0].length; y++) {
            for (Node[] loadedNode : loadedNodes) {
                if (loadedNode[y] == null) continue;
                loadedNode[y].setNodeCost(
                        startNode.worldX,
                        startNode.worldY,
                        goalNode.worldX,
                        goalNode.worldY
                );
            }
        }

    }


    /*private void openNode(Node node) {
        if (!node.open && !node.checked && !node.solid) {
            node.open = true;
            node.parent = currentNode;
            openedNodes.add(node);
        }
    }*/
    private void openNode(Node node) {
        if (!node.open && !node.checked && !node.solid) {

            int dx = Math.abs(node.worldX - currentNode.worldX);
            int dy = Math.abs(node.worldY - currentNode.worldY);

            int moveCost = (dx != 0 && dy != 0) ? 14 : 10;

            node.costG = currentNode.costG + moveCost;
            node.parent = currentNode;
            node.open = true;

            openedNodes.add(node);
        }
    }


    public Node getNodeAt(int tileX, int tileY) {
        return loadedNodes[tileX - fchunk.chunkX * fchunk.width][tileY - fchunk.chunkY * fchunk.height];
    }

    private void trackThePath() {
        path.clear();
        Node current = goalNode;

        while (current != startNode) {
            path.addFirst(current);
            current = current.parent;
        }

    }

    public void loadNodes() {

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (Chunk c : world.getVisibleChunks()) {
            minX = Math.min(minX, c.chunkX);
            minY = Math.min(minY, c.chunkY);
            maxX = Math.max(maxX, c.chunkX);
            maxY = Math.max(maxY, c.chunkY);
        }

        fchunk = world.getVisibleChunks().getFirst();

        dx = minX * fchunk.width;
        dy = minY * fchunk.height;

        int worldWidth = (maxX - minX + 1) * fchunk.width;
        int worldHeight = (maxY - minY + 1) * fchunk.height;

        loadedNodes = new Node[worldWidth][worldHeight];
        for (Chunk c : world.getVisibleChunks()) {
            for (Node n : c.node) {
                int x = n.worldX - dx;
                int y = n.worldY - dy;
                loadedNodes[x][y] = n;
            }
        }
    }
}

