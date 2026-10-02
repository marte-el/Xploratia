package items;

import HUD.ItemStack;
import entity.LivingEntity;
import entity.player.Player;

public class BowItem extends Item implements UsableItem {

    public static final int MAX_CHARGING_TICKS = 90; // 1.5 s
    public static final int MAX_SPEED = 25;

    public BowItem() {
        super("bow", new Properties().usable().setType(ItemTypes.BOW).setMaxStack(1));
    }

    @Override
    public int getMaxUseTime() {
        return MAX_CHARGING_TICKS;
    }

    @Override
    public void use(LivingEntity entity) {
        if (entity instanceof Player player) {
            ItemStack projectile = player.getProjectileForBow();
            if (projectile.isEmpty()) player.stopUsing();
        }
    }

    @Override
    public void releaseUsing(LivingEntity entity) {
        if (entity instanceof Player player) {
            ItemStack projectile = player.getProjectileForBow();
            if (projectile.isEmpty() || player.usingTicks < 30) player.stopUsing();
            else {
                double speed = MAX_SPEED * ((double) Math.min(player.usingTicks, MAX_CHARGING_TICKS) / MAX_CHARGING_TICKS);
                double facing = player.getFacingAngle();
                ArrowItem arrowItem = (ArrowItem) projectile.getItem();
                arrowItem.createArrow(player.getWorld(), speed, facing, player, 2);
                projectile.shrink(1);
            }
        } else {
            ItemStack projectile = entity.getProjectileForBow();
            ArrowItem arrowItem = (ArrowItem) projectile.getItem();
            double speed = MAX_SPEED * (double) Math.min(entity.usingTicks, MAX_CHARGING_TICKS) / MAX_CHARGING_TICKS;
            double facing = entity.getFacingAngle();
            arrowItem.createArrow(entity.getWorld(), speed, facing, entity, 1.5f);
        }
    }

    @Override
    public void stopUsing(LivingEntity entity) {

    }

    @Override
    public void whileUsing(LivingEntity entity) {
        if (entity instanceof Player player) {
            ItemStack projectile = player.getProjectileForBow();
            if (projectile.isEmpty()) player.stopUsing();
        }
    }
}
