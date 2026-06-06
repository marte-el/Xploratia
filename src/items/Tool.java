package items;

public abstract class Tool extends Item {

    ToolAndWeaponsLevels level;

    public Tool(String name, Properties properties, ToolAndWeaponsLevels level) {
        super(name, properties);

        this.level = level;
    }

    public ToolAndWeaponsLevels getLevel() {
        return level;
    }
}
