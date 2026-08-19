package items;

import items.tags.ItemTag;

public class Item {

    public String name;
    public ItemTypes type;
    public boolean placeable, L0Placeable, L1Placeable;
    public int maxStack;

    public Item(String name, Item.Properties properties) {
        this.name = name;
        this.type = properties.type;
        this.placeable = properties.placeable;
        this.L1Placeable = properties.L1Placeable;
        this.L0Placeable = properties.L0Placeable;
        this.maxStack = properties.maxStack;
    }

    public boolean hasTag(ItemTag tag) {
        return tag.hasItem(this);
    }


    public static class Properties {
        public ItemTypes type;
        public boolean placeable, L0Placeable, L1Placeable;
        public boolean usable = false;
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

        public Item.Properties usable() {
            usable = true;
            return this;
        }

        public Item.Properties setMaxStack(int maxStack) {
            this.maxStack = maxStack;
            return this;
        }
        public Item.Properties setType(ItemTypes type) {
            this.type = type;
            return this;
        }
    }
}
