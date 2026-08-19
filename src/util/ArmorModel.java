package util;


import items.ArmorType;

import java.awt.image.BufferedImage;

public class ArmorModel {

    public BufferedImage img;
    public EntityModelType modelType;
    public ArmorType armorType;

    public ArmorModel(BufferedImage img, EntityModelType modelType, ArmorType armorType) {
        this.img = img;
        this.modelType = modelType;
        this.armorType = armorType;
    }


}
