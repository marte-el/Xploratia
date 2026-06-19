package tiles.states.property_enums;

public enum FacingDir {
    NORTH,
    SOUTH,
    EAST,
    WEST;

    public static FacingDir rotate90ClockWay(FacingDir facingDir) {
        return switch (facingDir) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case WEST -> NORTH;
            case SOUTH -> WEST;
        };
    }

    public static boolean areSameOrientation(FacingDir facingDir1, FacingDir facingDir2) {
        return switch (facingDir1) {
            case NORTH, SOUTH -> facingDir2 == SOUTH || facingDir2 == NORTH;
            case EAST, WEST -> facingDir2 == EAST || facingDir2 == WEST;
        };
    }

    public static FacingDir rotateClockWay(FacingDir facingDir, int times) {
        FacingDir result = facingDir;
        for (int i = 0; i < times; i++) {
            result = rotate90ClockWay(result);
        }
        return result;
    }
    public static FacingDir rotate90AntiClockWay(FacingDir facingDir) {
        return switch (facingDir) {
            case NORTH -> WEST;
            case EAST -> NORTH;
            case WEST -> SOUTH;
            case SOUTH -> EAST;
        };
    }
    public static FacingDir getInverted(FacingDir facingDir) {
        return switch (facingDir) {
            case NORTH -> SOUTH;
            case EAST -> WEST;
            case WEST -> EAST;
            case SOUTH -> NORTH;
        };
    }
    public static boolean areInverted(FacingDir facingDir1, FacingDir facingDir2) {
        return switch (facingDir1) {
            case NORTH -> facingDir2 == SOUTH;
            case EAST -> facingDir2 == WEST;
            case WEST -> facingDir2 == EAST;
            case SOUTH -> facingDir2 == NORTH;
        };
    }
}
