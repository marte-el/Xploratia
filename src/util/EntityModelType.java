package util;

public enum EntityModelType {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    UP_1,
    DOWN_1,
    LEFT_1,
    RIGHT_1,
    UP_2,
    DOWN_2,
    LEFT_2,
    RIGHT_2;

    public String getBaseName() {
        String n = name();
        int idx = n.indexOf('_');
        return idx == -1 ? n : n.substring(0, idx);
    }

    public boolean isBase() {
        return !name().contains("_");
    }

    public boolean isCompatibleWith(EntityModelType other) {
        if (this == other) return true;
        if (!this.getBaseName().equals(other.getBaseName())) return false;
        return this.isBase() || other.isBase();
    }

}
