package items;

public class Weapon extends Item {

    public ToolAndWeaponsLevels level;
    public float damageMultiplier;
    public float attackCooldownMultiplier;
    public double reachAngle;
    public int reachDistance;

    public Weapon(String name, Properties properties, ToolAndWeaponsLevels level, float damageMultiplier, float attackCooldownMultiplier, double reachAngle, int reachDistance) {
        super(name, properties);
        this.attackCooldownMultiplier = attackCooldownMultiplier;
        this.damageMultiplier = damageMultiplier;
        this.reachAngle = reachAngle;
        this.reachDistance = reachDistance;
        this.level = level;
    }
    public ToolAndWeaponsLevels getLevel() {
        return level;
    }
}
