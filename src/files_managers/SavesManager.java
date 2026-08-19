package files_managers;

import main.GamePanel;
import main.Main;
import world.World;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Comparator;
import java.util.List;

public class SavesManager {

    public static World createWorld(String name, GamePanel gp, long seed) throws IOException {
        String path = "saves/" + name;
        Path folder = Path.of(path);
        Files.createDirectories(folder);

        String dbPath = folder.resolve("chunks.db").toString();
        World newWorld = new World(gp, seed, dbPath);

        Path dataFile = folder.resolve("data.gam");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeLong(seed);
        dos.writeLong(0);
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
        try {
            sorted = Files.list(SavesManager.getSavesFolder())
                    .filter(Files::isDirectory)
                    .sorted(Comparator.comparing((Path p) -> {
                        try {
                            return Files.readAttributes(p, BasicFileAttributes.class).creationTime();
                        } catch (IOException e) {
                            return FileTime.fromMillis(0);
                        }
                    }).reversed())
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return sorted;
    }

    public static World getWorldAtPath(String path) throws IOException {
        Path folder = Path.of("saves/" + path);

        // leer seed del archivo data.gam, no de la carpeta
        Path dataFile = folder.resolve("data.gam");
        byte[] data = Files.readAllBytes(dataFile);
        DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
        long seed = dis.readLong();
        Main.gamePanel.time = dis.readLong();

        String dbPath = folder.resolve("chunks.db").toString();
        World world = new World(Main.gamePanel, seed, dbPath);

        Path playerFile = folder.resolve("player_data.gam");
        byte[] playerBytes = Files.readAllBytes(playerFile);
        DataInputStream disPlayer = new DataInputStream(new ByteArrayInputStream(playerBytes));
        world.getPlayer().loadP(disPlayer);
        return world;
    }
    public static void saveWorld(World world, String name) throws IOException {
        world.chunkStorage.saveChunks(world.chunks);
        Path folder = Path.of("saves/" + name);
        Path dataFile = folder.resolve("data.gam");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeLong(world.seed);
        dos.writeLong(Main.gamePanel.time);
        Files.write(dataFile, bos.toByteArray());
        Path playerFile = folder.resolve("player_data.gam");
        Files.write(playerFile, EntitySaver.serializePlayer(world.getPlayer()));
    }


}
