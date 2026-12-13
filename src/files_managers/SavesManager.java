package files_managers;

import main.GamePanel;
import main.Main;
import world.FinalWorld;
import world.WLDType;
import world.World;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

public class SavesManager {
    public static void copy(String resRoute, Path destination) {
        try (InputStream in = SavesManager.class.getResourceAsStream(resRoute)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + resRoute);
            }
            Files.createDirectories(destination.getParent());
            Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public static World createWorld(String name, GamePanel gp, long seed) throws IOException {
        String path = "saves/" + name;
        Path folder = Path.of(path);
        Files.createDirectories(folder);

        String dbPath = folder.resolve("chunks.db").toString();

        World newWorld = new World(gp, seed, dbPath, name);

        Path dataFile = folder.resolve("data.gam");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeLong(seed);
        dos.writeLong(0);
        dos.writeUTF(WLDType.NORMAL.name);
        byte[] data = bos.toByteArray();
        Files.write(dataFile, data);

        Path playerFile = folder.resolve("player_data.gam");
        Files.write(playerFile, EntitySaver.serializePlayer(newWorld.getPlayer()));
        return newWorld;
    }

    public static Path getSavesFolder() {
        return Path.of("saves");
    }
    public static List<Path> getSortedWorlds() {
        List<Path> sorted;
        try (Stream<Path> stream = Files.list(getSavesFolder())) {
            sorted = stream.filter(Files::isDirectory)
                    .sorted(/* tu comparator */)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return sorted;
    }

    public static FinalWorld getFinalWorld(String path) {
        Path folder = Path.of("saves/" + path);
        String dbFinalWldPath = folder.resolve("final_world.db").toString();
        return new FinalWorld(Main.gamePanel, dbFinalWldPath, path);
    }

    public static World getWorldAtPath(String path) throws IOException {
        Path folder = Path.of("saves/" + path);

        // leer seed del archivo data.gam, no de la carpeta
        Path dataFile = folder.resolve("data.gam");
        byte[] data = Files.readAllBytes(dataFile);
        DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
        long seed = dis.readLong();
        Main.gamePanel.time = dis.readLong();

        WLDType type = WLDType.getType(dis.readUTF());

        String dbPath = folder.resolve("chunks.db").toString();
        String dbFinalWldPath = folder.resolve("final_world.db").toString();
        World world;

        switch (type) {
            case NORMAL -> world = new World(Main.gamePanel, seed, dbPath, path);
            case FINAL -> world = new FinalWorld(Main.gamePanel, dbFinalWldPath, path);
            case null -> throw new IllegalStateException("Data file has no world type");
        }

        Path playerFile = folder.resolve("player_data.gam");
        byte[] playerBytes = Files.readAllBytes(playerFile);
        DataInputStream disPlayer = new DataInputStream(new ByteArrayInputStream(playerBytes));
        world.getPlayer().loadP(disPlayer);
        return world;
    }

    public static void copyDimension(String name) {
        Path folder = Path.of("saves/" + name);
        boolean flag;
        Path file = folder.resolve("final_world.db");

        flag = Files.exists(file);

        if (!flag) copy("/final_world/final_world.db", folder.resolve("final_world.db"));
    }

    public static void saveWorld(World world, String name) throws IOException {
        world.chunkStorage.saveChunks(world.chunks);
        Path folder = Path.of("saves/" + name);
        Path dataFile = folder.resolve("data.gam");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeLong(world.seed);
        dos.writeLong(Main.gamePanel.time);
        dos.writeUTF(Main.gamePanel.world.getType().name);
        Files.write(dataFile, bos.toByteArray());
        Path playerFile = folder.resolve("player_data.gam");
        Files.write(playerFile, EntitySaver.serializePlayer(world.getPlayer()));
    }


}
