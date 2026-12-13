package world;

import main.GamePanel;

public class FinalWorld extends World {

    public FinalWorld(GamePanel gp, String dbPath, String name) {
        super(gp, 0, dbPath, name);
    }

    public FinalWorld(GamePanel gp) {
        super(gp);
    }

    @Override
    public Chunk generateChunk(int chunkX, int chunkY) {
        return null;
    }

    @Override
    public WLDType getType() {
        return WLDType.FINAL;
    }
}
