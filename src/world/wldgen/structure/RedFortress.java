package world.wldgen.structure;

import main.CollisionChecker;
import tiles.Tile;
import tiles.Tiles;
import tiles.states.property_enums.FacingDir;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.Queue;

public class RedFortress extends CompoundStructure {

    static List<ConnectedStructurePiece> possiblePieces = new ArrayList<>();
    static ConnectedStructurePiece startPiece;
    static ConnectedStructurePiece finalPiece;

    public static final List<ConnectionType> connTypes = registerConnectionTypes(RedFortress.class);

    public static final ConnectedStructurePiece HALL = registerStartPiece((StructureCreator.load("structure/red_fortress/hall")), createConnection(4, 0, 3, FacingDir.NORTH , ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setExit(), createConnection(4, 7, 3, FacingDir.SOUTH, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setExit(), createConnection(10, 3, 2, FacingDir.EAST, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setExit());
    public static final ConnectedStructurePiece TWO_WIDE_CORRIDOR = registerPiece(StructureCreator.load("structure/red_fortress/two_wide_corridor"), createConnection(0, 1, 2, FacingDir.WEST, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(10, 1, 2, FacingDir.EAST, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth());
    public static final ConnectedStructurePiece TWO_WIDE_FOUR_CROSSING = registerPiece(StructureCreator.load("structure/red_fortress/two_wide_four_crossing"), createConnection(4, 0, 2, FacingDir.NORTH, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(4, 9, 2, FacingDir.SOUTH, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(9, 4, 2, FacingDir.EAST, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(0, 4, 2, FacingDir.WEST, ConnectionType.F_3WIDE, Tiles.RED_BRICKS).setBoth());
    public static final ConnectedStructurePiece TWO_WIDE_THREE_CROSSING = registerPiece(StructureCreator.load("structure/red_fortress/two_wide_three_crossing"), createConnection(1, 0, 2, FacingDir.NORTH, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(6, 4, 2, FacingDir.EAST, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(1, 9, 2, FacingDir.SOUTH, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth());
    public static final ConnectedStructurePiece THREE_WIDE_CORRIDOR = registerPiece(StructureCreator.load("structure/red_fortress/three_wide_corridor"), createConnection(1, 0, 3, FacingDir.NORTH, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(1, 10, 3, FacingDir.SOUTH, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth());
    public static final ConnectedStructurePiece THREE_WIDE_FOUR_CROSSING = registerPiece(StructureCreator.load("structure/red_fortress/three_wide_four_crossing"), createConnection(4, 0, 3, FacingDir.NORTH, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(4, 10, 3, FacingDir.SOUTH, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(10, 4, 3, FacingDir.EAST, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(0, 4, 3, FacingDir.WEST, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth());
    public static final ConnectedStructurePiece THREE_WIDE_THREE_CROSSING = registerPiece(StructureCreator.load("structure/red_fortress/three_wide_three_crossing"), createConnection(1, 0, 3, FacingDir.NORTH, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(7, 4, 3, FacingDir.EAST, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(1, 10, 3, FacingDir.SOUTH, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setBoth());
    public static final ConnectedStructurePiece FINAL_ROOM = registerFinalPiece((StructureCreator.load("structure/red_fortress/final_room")), createConnection(0, 10, 3, FacingDir.WEST, ConnectionType.RF_3WIDE, Tiles.RED_BRICKS).setEntrance());
    public static final ConnectedStructurePiece RESTROOMS = registerPiece((StructureCreator.load("structure/red_fortress/restrooms")), createConnection(12, 8, 2, FacingDir.EAST, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth(), createConnection(0, 8, 2, FacingDir.WEST, ConnectionType.RF_2WIDE, Tiles.RED_BRICKS).setBoth());

    static int maxPieces = 20;


    public int getNumOfPossibleConnections() {
        return connTypes.size();
    }

    public static GeneratedCompoundStructure generateCompoundStructure(Random random) {
        long timeO = System.currentTimeMillis();
        Map<Point, ConnectedStructurePiece> pieces = new HashMap<>();
        Queue<Point> toProcess = new LinkedList<>();
        Point p = new Point(0,0);
        ConnectedStructurePiece start = startPiece.rotate(random.nextInt(4));
        start.boundingBox.setRelativePos(0, 0);
        pieces.put(p, start);
        toProcess.add(p);
        ConnectedStructurePiece current;
        while (!toProcess.isEmpty()) {
            if (pieces.size() >= maxPieces) {
                for (Point pieceLoc : toProcess) {
                    ConnectedStructurePiece piece = pieces.get(pieceLoc);
                    for (PossibleStructureConnection conn : piece.possibleConnections) {
                        if (!conn.isConnected()) conn.setHasToFill();
                    }
                }
                System.out.println("break:" + pieces.size());
                break;
            }
            Point currentLoc = toProcess.poll();
            current = pieces.get(currentLoc);
            System.out.println("conn of start piece: " + startPiece.possibleConnections.size());
            if (current == null) continue;
            for (PossibleStructureConnection conn : current.possibleConnections) {
                if (conn.isConnected()) continue;
                boolean gen = false;

                for (int j = 0; j < 3; j++) {

                    ConnectedStructurePiece randomPiece = getRandomPiece(random, conn.type).copy();
                    List<PossibleStructureConnection> shuffledPieceConnections = new ArrayList<>(randomPiece.possibleConnections);
                    Collections.shuffle(shuffledPieceConnections, random);

                    PossibleStructureConnection randomConnSelected = shuffledPieceConnections.stream().filter(currentConn -> {
                        return currentConn.type == conn.type && currentConn.isEntrance();
                    }).findFirst().orElse(null);

                    if (randomConnSelected == null) {
                        conn.setHasToFill();
                        continue;
                    }

                    for (int i = 0; i < 4; i++) {
                        FacingDir rotatedFacing = FacingDir.rotateClockWay(randomConnSelected.facing, i); // barato, primero
                        if (!FacingDir.areInverted(rotatedFacing, conn.facing)) continue; // descarta sin rotar nada

                        ConnectedStructurePiece rotatedRandomPiece = randomPiece.rotate(i); // solo si vale la pena


                        PossibleStructureConnection rotatedConn = rotatedRandomPiece.possibleConnections.stream()
                                .filter(c -> c.type == randomConnSelected.type && c.isEntrance() && FacingDir.areInverted(c.facing, conn.facing))
                                .findFirst()
                                .orElse(null);

                        if (rotatedConn == null) continue;

                        Point newPos = new Point(
                                currentLoc.x + conn.offset.x - rotatedConn.offset.x,
                                currentLoc.y + conn.offset.y - rotatedConn.offset.y
                        );
                        rotatedRandomPiece.boundingBox.setRelativePos(newPos.x, newPos.y);
                        boolean canGenerate = true;
                        for (Map.Entry<Point, ConnectedStructurePiece> entry : pieces.entrySet()) {
                            if (CollisionChecker.boundingBoxesIntersecting(entry.getValue().boundingBox, rotatedRandomPiece.boundingBox) && entry.getValue() != current) {
                                canGenerate = false;
                                break;
                            }
                        }
                        if (!canGenerate) continue;
                        gen = true;
                        conn.setIsConnected();
                        rotatedConn.setIsConnected();
                        pieces.put(newPos, rotatedRandomPiece);
                        toProcess.add(newPos);
                        break;

                    }
                }
                if (!gen) {
                    conn.setHasToFill();
                }
            }
        }
        Queue<Point> allLocations = new LinkedList<>(pieces.keySet());
        setFinalPiece(random, pieces, allLocations);
        long tf = System.currentTimeMillis() - timeO;
        //System.out.println("time to gen structure: " + tf);
        return new GeneratedCompoundStructure(pieces);
    }


    public static void setFinalPiece(Random random, Map<Point, ConnectedStructurePiece> pieces, Queue<Point> toProcess) {
        boolean placed = false;
        ConnectedStructurePiece current;
        while (!toProcess.isEmpty()) {

            Point currentLoc = toProcess.poll();
            current = pieces.get(currentLoc);

            if (current == null) continue;
            for (PossibleStructureConnection conn : current.possibleConnections) {
                if (conn.isConnected()) continue;

                ConnectedStructurePiece finalPiece = FINAL_ROOM.copy();
                List<PossibleStructureConnection> shuffledPieceConnections = new ArrayList<>(finalPiece.possibleConnections);
                Collections.shuffle(shuffledPieceConnections, random);

                PossibleStructureConnection finalRoomConnection = finalPiece.possibleConnections.stream().filter(currentConn -> {
                    return currentConn.type == conn.type && currentConn.isEntrance();
                }).findFirst().orElse(null);

                if (finalRoomConnection == null) {
                    conn.setHasToFill();
                    continue;
                }

                for (int i = 0; i < 4; i++) {
                    FacingDir rotatedFacing = FacingDir.rotateClockWay(finalRoomConnection.facing, i); // barato, primero
                    if (!FacingDir.areInverted(rotatedFacing, conn.facing)) continue; // descarta sin rotar nada

                    ConnectedStructurePiece rotatedRandomPiece = finalPiece.rotate(i); // solo si vale la pena


                    PossibleStructureConnection rotatedConn = rotatedRandomPiece.possibleConnections.stream()
                            .filter(c -> c.type == finalRoomConnection.type && c.isEntrance() && FacingDir.areInverted(c.facing, conn.facing))
                            .findFirst()
                            .orElse(null);

                    if (rotatedConn == null) continue;

                    Point newPos = new Point(
                            currentLoc.x + conn.offset.x - rotatedConn.offset.x,
                            currentLoc.y + conn.offset.y - rotatedConn.offset.y
                    );
                    rotatedRandomPiece.boundingBox.setRelativePos(newPos.x, newPos.y);
                    boolean canGenerate = true;
                    for (Map.Entry<Point, ConnectedStructurePiece> entry : pieces.entrySet()) {
                        if (CollisionChecker.boundingBoxesIntersecting(entry.getValue().boundingBox, rotatedRandomPiece.boundingBox) && entry.getValue() != current) {
                            canGenerate = false;
                            break;
                        }
                    }
                    if (!canGenerate) continue;
                    conn.setIsConnected();
                    rotatedConn.setIsConnected();
                    pieces.put(newPos, rotatedRandomPiece);
                    toProcess.add(newPos);
                    placed = true;
                    return;

                }
            }
        }
    }


    static void setStartPiece(ConnectedStructurePiece piece) {
        startPiece = piece;
    }

    static void setFinalPiece(ConnectedStructurePiece piece) {
        finalPiece = piece;
    }

    static void addPossiblePiece(ConnectedStructurePiece piece) {
        possiblePieces.add(piece);
    }

    static List<ConnectedStructurePiece> getPossiblePieces() {
        return possiblePieces;
    }

    static ConnectedStructurePiece registerPiece(StructurePiece piece, PossibleStructureConnection... connections) {
        if (piece == null) return null;
        ConnectedStructurePiece connected = piece.toConnected(List.of(connections));
        addPossiblePiece(connected);
        return connected;
    }
    static ConnectedStructurePiece registerFinalPiece(StructurePiece piece, PossibleStructureConnection... connections) {
        if (piece == null) return null;
        ConnectedStructurePiece connected = piece.toConnected(List.of(connections));
        setFinalPiece(connected);
        return connected;
    }

    static ConnectedStructurePiece registerStartPiece(StructurePiece piece, PossibleStructureConnection... connections) {
        if (piece == null) return null;
        ConnectedStructurePiece connected = piece.toConnected(List.of(connections));
        setStartPiece(connected);
        return connected;
    }

    static List<ConnectionType> registerConnectionTypes(Class<? extends CompoundStructure> clazz) {
        List<ConnectionType> possibleConnections = new ArrayList<>(ConnectionType.getConnectionsOfClass(clazz));
        return List.copyOf(possibleConnections);
    }
    static PossibleStructureConnection createConnection(int offsetX, int offsetY, int width, FacingDir facing, ConnectionType type, Tile fillTile) {
        return new PossibleStructureConnection(offsetX, offsetY, width, facing, type, fillTile);
    }

    static ConnectedStructurePiece getRandomPiece(Random random, ConnectionType compatible) {
        List<ConnectedStructurePiece> filtered = getPossiblePieces().stream().filter(p -> {
            for (PossibleStructureConnection conn : p.possibleConnections) {
                if (conn.type == compatible) {
                    return true;
                }
            }
            return false;
        }).toList();
        return filtered.get(random.nextInt(filtered.size()));
    }
}
