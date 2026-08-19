package world.wldgen.structure;

import tiles.Tile;
import tiles.states.property_enums.FacingDir;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class CompoundStructure {
    static List<ConnectedStructurePiece> possiblePieces = new ArrayList<>();
    static ConnectedStructurePiece startPiece;
    static int maxPieces;

    public static ConnectedStructurePiece registerPiece(StructurePiece piece, PossibleStructureConnection... connections) {
        if (piece == null) return null;
        ConnectedStructurePiece connected = piece.toConnected(List.of(connections));
        possiblePieces.add(connected);
        return connected;
    }
    public static ConnectedStructurePiece registerStartPiece(StructurePiece piece, PossibleStructureConnection... connections) {
        if (piece == null) return null;
        ConnectedStructurePiece connected = piece.toConnected(List.of(connections));
        startPiece = connected;
        return connected;
    }
    public static List<ConnectionType> registerConnectionTypes(Class<? extends CompoundStructure> clazz) {
        List<ConnectionType> possibleConnections = new ArrayList<>(ConnectionType.getConnectionsOfClass(clazz));
        return List.copyOf(possibleConnections);
    }
    public static PossibleStructureConnection createConnection(int offsetX, int offsetY, int width, FacingDir facing, ConnectionType type, Tile fillTile) {
        return new PossibleStructureConnection(offsetX, offsetY, width, facing, type, fillTile);
    }

    public static ConnectedStructurePiece getRandomPiece(Random random) {
        return possiblePieces.get(random.nextInt(possiblePieces.size()));
    }

    public static StructurePlacement generate(Random random) {
        return null;
    }
}
