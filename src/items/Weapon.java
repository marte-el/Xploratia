package items;

public abstract class Weapon extends Item {

    ToolAndWeaponsLevels level;
    float damageMultiplier;

    public Weapon(String name, Properties properties, ToolAndWeaponsLevels level) {
        super(name, properties);
        this.level = level;
    }
    public ToolAndWeaponsLevels getLevel() {
        return level;
    }
}
