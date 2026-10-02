package world;

import main.GamePanel;

public class FinalWorld extends World {

    public FinalWorld(GamePanel gp, long seed, String dbPath) {
        super(gp, seed, dbPath);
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
