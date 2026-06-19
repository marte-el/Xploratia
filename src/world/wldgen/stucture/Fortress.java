package world.wldgen.stucture;

import main.CollisionChecker;
import tiles.Tiles;
import tiles.states.property_enums.FacingDir;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Fortress extends CompoundStructure {

    public static final List<ConnectionType> connTypes = registerConnectionTypes(Fortress.class);

    public static final ConnectedStructurePiece MAIN_ROOM = registerStartPiece((StructureCreator.load("structure/fortress/main_room")), createConnection(3, 0, 3, FacingDir.NORTH , ConnectionType.F_3WIDE, Tiles.BRICKS).setExit());
    public static final ConnectedStructurePiece STRAIGHT_CORRIDOR = registerPiece(StructureCreator.load("structure/fortress/straight_corridor"), createConnection(1, 0, 3, FacingDir.NORTH, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth(), createConnection(1, 10, 3, FacingDir.SOUTH, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth());
    public static final ConnectedStructurePiece FOUR_CROSSING_CORRIDOR = registerPiece(StructureCreator.load("structure/fortress/four_crossing_corridor"), createConnection(5, 0, 3, FacingDir.NORTH, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth(), createConnection(5, 12, 3, FacingDir.SOUTH, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth(), createConnection(12, 5, 3, FacingDir.EAST, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth(), createConnection(0, 5, 3, FacingDir.WEST, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth());
    public static final ConnectedStructurePiece THREE_CROSSING_CORRIDOR = registerPiece(StructureCreator.load("structure/fortress/three_crossing_corridor"), createConnection(5, 0, 3, FacingDir.NORTH, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth(), createConnection(12, 5, 3, FacingDir.EAST, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth(), createConnection(0, 5, 3, FacingDir.WEST, ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth());
    public static final ConnectedStructurePiece ROOM = registerPiece((StructureCreator.load("structure/fortress/room")), createConnection(3, 0, 3, FacingDir.NORTH , ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth(), createConnection(0, 3, 3, FacingDir.WEST , ConnectionType.F_3WIDE, Tiles.BRICKS).setBoth());
    public static final ConnectedStructurePiece SPAWNER_ROOM = registerPiece((StructureCreator.load("structure/fortress/spawner_room")), createConnection(4, 7, 3, FacingDir.SOUTH , ConnectionType.F_3WIDE, Tiles.BRICKS).setEntrance());

    static {
        maxPieces = 15;
    }

    public int getNumOfPossibleConnections() {
        return connTypes.size();
    }

    public static GeneratedCompoundStructure generateCompoundStructure(Random random) {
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
                break;
            }
            Point currentLoc = toProcess.poll();
            current = pieces.get(currentLoc);

            if (current == null) continue;

            for (PossibleStructureConnection conn : current.possibleConnections) {
                if (conn.isConnected()) continue;
                System.out.println("Probando conexion: " + conn.type + " facing=" + conn.facing);

                ConnectedStructurePiece randomPiece = getRandomPiece(random).copy();
                List<PossibleStructureConnection> shuffledPieceConnections = new ArrayList<>(randomPiece.possibleConnections);
                Collections.shuffle(shuffledPieceConnections, random);

                PossibleStructureConnection randomConnSelected = shuffledPieceConnections.stream().filter(currentConn -> {
                    System.out.println("----current con: " + currentConn.type + " " + currentConn.isEntrance());
                    System.out.println("----conn: " + conn.type);

                    return currentConn.type == conn.type && currentConn.isEntrance();
                }).findFirst().orElse(null);

                if (randomConnSelected == null) {
                    System.out.println("  No se encontró conexión de entrada compatible de tipo " + conn.type);
                    conn.setHasToFill();
                    continue;
                }

                ConnectedStructurePiece baseRandomPiece = randomPiece.copy();
                boolean gen = false;
                for (int i = 0; i < 4; i++) {
                    ConnectedStructurePiece rotatedRandomPiece = baseRandomPiece;
                    rotatedRandomPiece = rotatedRandomPiece.rotate(i);


                    FacingDir rotatedFacing = FacingDir.rotateClockWay(randomConnSelected.facing, i);
                    System.out.println("\n=== Rotación " + i + " ===");
                    System.out.println("Pieza original: " + randomPiece.width + "x" + randomPiece.height);
                    System.out.println("Pieza rotada: " + rotatedRandomPiece.width + "x" + rotatedRandomPiece.height);


                    System.out.println("randomConnSelected: offset(" + randomConnSelected.offset.x + "," + randomConnSelected.offset.y + ") facing=" + rotatedFacing);
                    if (FacingDir.areInverted(rotatedFacing, conn.facing)) {
                        PossibleStructureConnection rotatedConn = rotatedRandomPiece.possibleConnections.stream()
                                .filter(c -> c.type == randomConnSelected.type && c.isEntrance() && FacingDir.areInverted(c.facing, conn.facing))
                                .findFirst()
                                .orElse(null);

                        if (rotatedConn == null) continue;
                        System.out.println("conn (pieza actual): offset(" + conn.offset.x + "," + conn.offset.y + ") facing=" + conn.facing);
                        System.out.println("rotatedConn: offset(" + rotatedConn.offset.x + "," + rotatedConn.offset.y + ") facing=" + rotatedConn.facing);
                        System.out.println("currentLoc: (" + currentLoc.x + "," + currentLoc.y + ")");
                        System.out.println("newPos = (" + currentLoc.x + "+" + conn.offset.x + ") - (" + rotatedConn.offset.x + ") = " + (currentLoc.x + conn.offset.x - rotatedConn.offset.x));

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
                if (!gen) conn.setHasToFill();
            }
        }
        return new GeneratedCompoundStructure(pieces);
    }



}
