package items;

public class Item {

    public String name;
    public ItemTypes type;
    public boolean placeable, L0Placeable, L1Placeable;
    public int attackCooldownMultiplier;
    public int damageMultiplier;
    public double reachAngle;
    public int maxStack;

    public Item(String name, Item.Properties properties) {
        this.name = name;
        this.type = properties.type;
        this.placeable = properties.placeable;
        this.L1Placeable = properties.L1Placeable;
        this.L0Placeable = properties.L0Placeable;
        this.reachAngle = properties.reachAngle;
        this.maxStack = properties.maxStack;
        this.attackCooldownMultiplier = properties.attackCooldownMultiplier;
        this.damageMultiplier = properties.damageMultiplier;
    }


    public static class Properties {
        public ItemTypes type;
        public boolean placeable, L0Placeable, L1Placeable;
        public int attackCooldownMultiplier = 1;
        public int damageMultiplier = 1;
        public double reachAngle = 0;
        public int maxStack = 32;

        public Item.Properties placeable() {
            this.placeable = true;
            return this;
        }
        public Item.Properties L0Placeable() {
            this.L0Placeable = true;
            return this;
        }
        public Item.Properties L1Placeable() {
            this.L1Placeable = true;
            return this;
        }

        public Item.Properties setMaxStack(int maxStack) {
            this.maxStack = maxStack;
            return this;
        }
        public Item.Properties setReachAngle(double reachAngleRad) {
            this.reachAngle = reachAngleRad;
            return this;
        }
        public Item.Properties setType(ItemTypes type) {
            this.type = type;
            return this;
        }
        public Item.Properties setDamageMultiplier(int damageMultiplier) {
            this.damageMultiplier = damageMultiplier;
            return this;
        }
        public Item.Properties setAttackCooldownMultiplier(int attackCooldown) {
            this.attackCooldownMultiplier = attackCooldown;
            return this;
        }
    }
}
