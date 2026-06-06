package items;

public class Sword extends Weapon {
    public Sword(String name, ToolAndWeaponsLevels level) {
        super(name, new Properties().setAttackCooldownMultiplier(2).setReachAngle(140).setDamageMultiplier(3).setType(ItemTypes.SWORD).setMaxStack(1), level);
    }
}
