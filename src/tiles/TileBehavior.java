package tiles;

import items.ItemTypes;

public abstract class TileBehavior {

    public TileBehavior() {

    }


    public static class Properties {

        boolean hasCollision = false;
        boolean usable = false;
        boolean dynamic = false;
        boolean L0Placeable, L1Placeable = false;
        boolean simple = false;
        float hardness = 1f;
        ItemTypes correctTool = ItemTypes.NO_CORRECT_TOOL;
        boolean requiresCorrectToolForDrops = false;


        public static TileBehavior.Properties of() {
            return new Properties();
        }

        public TileBehavior.Properties hasCollision() {
            this.hasCollision = true;
            return this;
        }

        public TileBehavior.Properties requiresCorrectToolForDrops() {
            this.requiresCorrectToolForDrops = true;
            return this;
        }

        public TileBehavior.Properties hardness(float hardness) {
            this.hardness = hardness;
            return this;
        }

        public TileBehavior.Properties usable() {
            this.usable = true;
            return this;
        }

        public TileBehavior.Properties simple() {
            this.simple = true;
            return this;
        }

        public TileBehavior.Properties dynamic() {
            this.dynamic = true;
            return this;
        }

        public TileBehavior.Properties L0Placeable() {
            this.L0Placeable = true;
            return this;
        }

        public TileBehavior.Properties L1Placeable() {
            this.L1Placeable = true;
            return this;
        }

        public TileBehavior.Properties correctTool(ItemTypes correct) {
            this.correctTool = correct;
            return this;
        }

    }
}
