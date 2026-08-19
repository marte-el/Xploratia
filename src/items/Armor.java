package items;

public class Armor extends Item {

    public float damageResistance;
    public ArmorType type;

    public Armor(String name, Properties properties, float damageResistance, ArmorType type) {
        super(name, properties);
        this.damageResistance = damageResistance;
        this.type = type;
    }
}
