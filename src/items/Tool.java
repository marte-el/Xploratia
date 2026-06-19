package items;

public class Tool extends Item {

    ToolAndWeaponsLevels level;
    float breakingBoost;

    public Tool(String name, Properties properties, ToolAndWeaponsLevels level, float breakingBoost) {
        super(name, properties);

        this.breakingBoost = breakingBoost;
        this.level = level;
    }

    public ToolAndWeaponsLevels getLevel() {
        return level;
    }

    public float getBreakingBoost() {
        return breakingBoost;
    }
}
