package util;

import items.ArmorType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ArmorCombination {

    public List<ArmorType> pieces = new ArrayList<>();

    public ArmorCombination(ArmorType... types) {
        pieces.addAll(Arrays.asList(types));
    }
    public ArmorCombination(List<ArmorType> types) {
        pieces = types;
    }

    public boolean hasHelmet() {
        return pieces.contains(ArmorType.HELMET);
    }
    public boolean hasChestplate() {
        return pieces.contains(ArmorType.CHESTPLATE);
    }
    public boolean hasPants() {
        return pieces.contains(ArmorType.PANTS);
    }
    public boolean hasBoots() {
        return pieces.contains(ArmorType.BOOTS);
    }
    public boolean hasLegs() {
        return pieces.contains(ArmorType.PANTS) || pieces.contains(ArmorType.BOOTS);
    }


}
