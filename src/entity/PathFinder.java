package entity;

import world.Chunk;
import world.World;

import java.util.ArrayList;
import java.util.List;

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

    public List<Node> findPath(int startX, int startY, int goalX, int goalY) {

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
        return path;
    }


    public void setGoalNode(int tileX, int tileY) {
        loadedNodes[tileX - dx][tileY - dy].goal = true;
        goalNode = loadedNodes[tileX - dx][tileY - dy];
    }

    public void setStartNode(int tileX, int tileY) {
        loadedNodes[tileX - dx][tileY - dy].start = true;
        startNode = loadedNodes[tileX - dx][tileY - dy];
        currentNode = startNode;
    }

    public void search() {
        while (!goalReached && step < 500) {
            int x = currentNode.worldX - dx;
            int y = currentNode.worldY - dy;
            currentNode.checked = true;
            checkedNodes.add(currentNode);
            openedNodes.remove(currentNode);
            Node up = null;
            Node down = null;
            Node left = null;
            Node right = null;
            // sides
            if (y > 0) {
                up = loadedNodes[x][y - 1];
                openNode(up);
            }
            if (y < loadedNodes[0].length - 1) {
                down = loadedNodes[x][y + 1];
                openNode(down);
            }
            if (x > 0) {
                left = loadedNodes[x - 1][y];
                openNode(left);
            }
            if (x < loadedNodes.length - 1) {
                right = loadedNodes[x + 1][y];
                openNode(right);
            }
            // diagonals
            if (x > 0 && y > 0)
                if (!(up.solid || left.solid))
                    openNode(loadedNodes[x - 1][y - 1]);
            if (x < loadedNodes.length - 1 && y > 0 && right != null)
                if (!(up.solid || right.solid))
                    openNode(loadedNodes[x + 1][y - 1]);
            if (x > 0 && y < loadedNodes[0].length - 1 && down != null)
                if (!(down.solid || left.solid))
                    openNode(loadedNodes[x - 1][y + 1]);
            if (x < loadedNodes.length - 1 && y < loadedNodes[0].length - 1 && down != null && right != null)
                if (!(down.solid || right.solid))
                    openNode(loadedNodes[x + 1][y + 1]);

            if (openedNodes.isEmpty()) {
                path.clear();
                break;
            }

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
        return loadedNodes[tileX - dx][tileY - dy];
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

