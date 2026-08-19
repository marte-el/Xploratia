package items;

import java.util.Arrays;

public enum ArmorType {
    HELMET,
    CHESTPLATE,
    PANTS,
    BOOTS,
    LEGS;

    public static ArmorType getByOrdinal(int ordinal) {
        return Arrays.stream(ArmorType.values()).filter(t -> t.ordinal() == ordinal).findFirst().orElse(null);
    }
}
