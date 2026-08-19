package files_managers;

import entity.player.Player;
import world.World;

import java.io.*;

public class EntitySaver {

    public static byte[] serializePlayer(Player player) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(bos)) {

            player.saveP(dos);

            return bos.toByteArray();
        }
    }
    public static Player deserializePlayer(byte[] data, World world) throws IOException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             DataInputStream dis = new DataInputStream(bis)) {

            Player player = new Player(world);
            player.loadP(dis);

            return player;
        }
    }

}
