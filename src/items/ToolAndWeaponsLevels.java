package items;

public enum ToolAndWeaponsLevels {
    NAT,
    WOODEN,
    STONE,
    IRON;

    public boolean isGreaterThan(ToolAndWeaponsLevels level) {
        return this.ordinal() > level.ordinal();
    }
    public boolean isGreaterOrEqualThan(ToolAndWeaponsLevels level) {
        return this.ordinal() >= level.ordinal();
    }
}
