package world.wldgen.structure;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Shack extends CompoundStructure {

    public static final List<ConnectionType> connTypes = registerConnectionTypes(Shack.class);

    public static final ConnectedStructurePiece SHACK = registerPiece((StructureCreator.load("structure/shack")));

    static {
        maxPieces = 15;
    }

    public int getNumOfPossibleConnections() {
        return connTypes.size();
    }

    public static GeneratedCompoundStructure generateCompoundStructure(Random random) {

        long timeO = System.currentTimeMillis();
        ConnectedStructurePiece piece = SHACK.copy();
        int timesToRotate = random.nextInt(4);
        piece.rotate(timesToRotate);
        Map<Point, ConnectedStructurePiece> map = new HashMap<>();
        map.put(new Point(0,0), piece);

        long tf = System.currentTimeMillis() - timeO;
        //System.out.println("time to gen shack: " + tf);
        return new GeneratedCompoundStructure(map);
    }



}
