package world;

import entity.EntityType;
import main.GamePanel;
import tiles.tile_entities.ChestTileEntity;
import tiles.tile_entities.LootChestTileEntity;
import tiles.tile_entities.SpawnerTileEntity;
import tiles.tile_entities.TileEntity;
import util.loot_tables.ChestLootTableTypes;

import java.io.*;
import java.sql.*;
import java.util.List;

public class ChunkStorage {

    private final Connection conn;

    public ChunkStorage(String dbPath) {
        Connection tmp = null;
        try {
            tmp = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            tmp.setAutoCommit(false);
        } catch (SQLException e) {
            System.err.println("Connection error: " + e.getMessage());
            e.printStackTrace();
        }
        conn = tmp;
        if (conn != null) {
            init();
        }
    }

    private void init() {
        try {
            conn.createStatement().execute("""
                        CREATE TABLE IF NOT EXISTS chunks (
                            x    INTEGER NOT NULL,
                            y    INTEGER NOT NULL,
                            data BLOB    NOT NULL,
                            PRIMARY KEY (x, y)
                        )
                    """);
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Save ---

    public void saveChunk(Chunk chunk) {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT OR REPLACE INTO chunks (x, y, data) VALUES (?, ?, ?)")) {
            byte[] data = serialize(chunk);
            stmt.setInt(1, chunk.chunkX);
            stmt.setInt(2, chunk.chunkY);
            stmt.setBytes(3, data);
            stmt.executeUpdate();
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveChunks(List<Chunk> chunks) {

        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT OR REPLACE INTO chunks (x, y, data) VALUES (?, ?, ?)")) {
            for (var chunk : chunks) {
                stmt.setInt(1, chunk.chunkX);
                stmt.setInt(2, chunk.chunkY);
                stmt.setBytes(3, serialize(chunk));
                stmt.addBatch();
            }
            stmt.executeBatch();
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Load ---

    public Chunk loadChunk(int x, int y, GamePanel gp) {
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT data FROM chunks WHERE x = ? AND y = ?")) {
            stmt.setInt(1, x);
            stmt.setInt(2, y);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) return null; // chunk doesn't already exist
            Chunk chunk = deserialize(rs.getBytes("data"), x, y, gp);
            chunk.setDirty();
            return chunk;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    private byte[] serialize(Chunk chunk) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(bos)) {

            dos.writeInt(chunk.palette.length);
            for (int p : chunk.palette) dos.writeInt(p);
            for (int d : chunk.blockData) dos.writeInt(d);
            for (int m : chunk.blockMeta) dos.writeInt(m);

            var tileEntities = chunk.tileEntityManager.tileEntities;
            dos.writeInt(tileEntities.size());
            for (TileEntity te : tileEntities) {
                dos.writeUTF(te.getType());
                te.save(dos);
            }

            return bos.toByteArray();
        }
    }

    private Chunk deserialize(byte[] data, int chunkX, int chunkY, GamePanel gp) throws IOException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             DataInputStream dis = new DataInputStream(bis)) {

            int paletteSize = dis.readInt();
            int[] palette = new int[paletteSize];
            for (int i = 0; i < paletteSize; i++) palette[i] = dis.readInt();

            int size = 32 * 32 * 2;
            int[] blockData = new int[size];
            for (int i = 0; i < size; i++) blockData[i] = dis.readInt();

            int[] blockMeta = new int[size];
            for (int i = 0; i < size; i++) blockMeta[i] = dis.readInt();

            Chunk chunk = new Chunk(chunkX, chunkY, 32, 32, 2, palette, blockData, blockMeta, gp);

            int teCount = 0;
            try {
                teCount = dis.readInt();
            } catch (EOFException e) {
                return chunk;
            }
            for (int i = 0; i < teCount; i++) {
                String type = dis.readUTF();
                TileEntity te = createTileEntity(type, gp.world); // factory method
                te.load(dis);
                te.world = gp.world;
                te.chunk = chunk;
                chunk.tileEntityManager.tileEntities.add(te);
            }

            return chunk;
        }
    }

    public static TileEntity createTileEntity(String type, World world) {
        return switch (type) {
            case "loot_chest" -> new LootChestTileEntity( 0, 0, 0, world, null);
            case "chest" -> new ChestTileEntity(0, 0, 0, world); // temporal, overwrite in load()
            case "spawner" -> new SpawnerTileEntity(0, 0, 0, EntityType.ZOMBIE, world, -1);
            default -> throw new IllegalArgumentException("Unknown TileEntity type: " + type);
        };
    }

    public void close() throws SQLException {
        conn.close();
    }
}