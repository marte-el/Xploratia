package world.wldgen;

import java.io.DataOutputStream;
import java.io.FileOutputStream;
@Deprecated
public class WorldWriter {
    public static void main(String[] args) {
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream("1.0.2.gam"))) {
            // HEADER
            out.writeInt(1); // version
            out.writeInt(5); // chunkCount

            // CHUNK 0
            out.writeInt(0); // chunkX
            out.writeInt(0); // chunkY
            out.writeInt(32); // width
            out.writeInt(32); // height
            out.writeInt(2); // layers

            // palette
            out.writeInt(6); // paletteSize
            out.writeInt(0); // air
            out.writeInt(1); // grass
            out.writeInt(2); // water
            out.writeInt(3); // bricks
            out.writeInt(4); // closed door
            out.writeInt(5); // opened door

            // blockData: layer 0
            for (int i = 0; i < 32*32; i++) {
                out.writeInt(1); // layer 0 = grass
            }

            // blockData: layer 1
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 31; x++) {

                    out.writeInt(0); // resto aire

                }
                out.writeInt(4);
            }

            for (int i = 0; i < 32*32*2; i++) out.writeInt(0);


            out.writeInt(1); // chunkX
            out.writeInt(0); // chunkY
            out.writeInt(32); // width
            out.writeInt(32); // height
            out.writeInt(2); // layers

            // palette

            out.writeInt(4);
            out.writeInt(0);
            out.writeInt(1);
            out.writeInt(2);
            out.writeInt(3);

            // blockData: layer 0
            for (int i = 0; i < 32*32; i++) out.writeInt(2);

            // blockData: layer 1
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 32; x++) {
                    if ((y == 0 || y == 31 || x == 0 || x == 31)) out.writeInt(3);
                    else out.writeInt(0);
                }
            }
            for (int i = 0; i < 32*32*2; i++) out.writeInt(0);

            out.writeInt(0); // chunkX
            out.writeInt(1); // chunkY
            out.writeInt(32); // width
            out.writeInt(32); // height
            out.writeInt(2); // layers

            // palette
            out.writeInt(4);
            out.writeInt(0);
            out.writeInt(1);
            out.writeInt(2);
            out.writeInt(3);

            // blockData: layer 0
            for (int i = 0; i < 32*32; i++) out.writeInt(2);

            // blockData: layer 1
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 32; x++) {
                    if ((y == 0 || y == 31 || x == 0 || x == 31)) out.writeInt(3);
                    else out.writeInt(0);
                }
            }
            for (int i = 0; i < 32*32*2; i++) out.writeInt(0);

            out.writeInt(1); // chunkX
            out.writeInt(1); // chunkY
            out.writeInt(32); // width
            out.writeInt(32); // height
            out.writeInt(2); // layers

            // palette
            out.writeInt(4); // size
            out.writeInt(0);
            out.writeInt(1);
            out.writeInt(2);
            out.writeInt(3);

            // blockData: layer 0
            for (int i = 0; i < 32*32; i++) out.writeInt(2);

            // blockData: layer 1
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 32; x++) {
                    if ((y == 0 || y == 31 || x == 0 || x == 31)) out.writeInt(3);
                    else out.writeInt(0);
                }
            }
            for (int i = 0; i < 32*32*2; i++) out.writeInt(0);

            out.writeInt(-1); // chunkX
            out.writeInt(-1); // chunkY
            out.writeInt(32); // width
            out.writeInt(32); // height
            out.writeInt(2); // layers

            // palette
            out.writeInt(4);
            out.writeInt(0);
            out.writeInt(1);
            out.writeInt(2);
            out.writeInt(3);

            // blockData: layer 0
            for (int i = 0; i < 32*32; i++) out.writeInt(2);

            // blockData: layer 1
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 32; x++) {
                    if ((y == 0 || y == 31 || x == 0 || x == 31)) out.writeInt(3);
                    else out.writeInt(0);
                }
            }
            for (int i = 0; i < 32*32*2; i++) out.writeInt(0);

            System.out.println("1.0.2.gam file created correctly.");
        } catch (Exception e) {
            System.err.println("Algo va mal " + e);
        }
    }
}
