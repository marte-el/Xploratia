package items;

import entity.ArrowEntity;
import entity.LivingEntity;
import main.GamePanel;
import world.World;

import java.awt.*;

public class ArrowItem extends Item {
    public ArrowItem() {
        super("arrow", new Properties().setMaxStack(64).setType(ItemTypes.ARROW));
    }

    public void createArrow(World world, double speed, double angleInRad, LivingEntity entity, double baseDamage) {
        Point pos = entity.getWorldPos();
        pos.x += GamePanel.tileSize /2;
        pos.y += GamePanel.tileSize/2;
        ArrowEntity arrow = ArrowEntity.create(world, speed, angleInRad, pos, entity, baseDamage);
        world.addEntity(arrow);
    }
}
