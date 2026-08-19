package entity;

import HUD.ItemStack;
import entity.player.Player;
import items.UsableItem;
import world.World;

import java.awt.*;

public abstract class LivingEntity extends Entity {

    public int usingTicks = 0;
    public ItemStack usingItem = new ItemStack();
    private double facingAngle;

    public LivingEntity(World world, String name) {
        super(world, name);
    }

    public void damageEntity(Entity origin, double amount) {
        if (this instanceof Player pl) {
            if (pl.creative || pl.dead) return;
            amount = amount / pl.inventory.getArmorProtection();
        }
        if (this.hitCounter >= maxHit && origin.attackCounter >= origin.maxAttack) {
            this.health -= amount;

            this.dxHit = this.worldX - origin.worldX;
            this.dyHit = this.worldY - origin.worldY;
            this.knockbackReceived = origin.knockbackCapacity;
            this.damaging = true;
            this.damageInd = 0;
            this.hitCounter = 0;
        }

        if (this.health <= 0) {
            kill();
            System.out.println(this.name + " was killed by " + origin.name);
        }
    }

    @Override
    public void update() {
        usingItem = isUsingItem() && getItemOnHand().getItem() instanceof UsableItem ? getItemOnHand() : new ItemStack();
        hitCounter++;
        attackCounter++;
        if (damageInd > 30) {
            damaging = false;
            damageInd = 0;
        }
        if (damaging) {
            damageInd++;
        }
    }

    public void setAngle(double rawAngleInRad) {
        double normalized = rawAngleInRad % (2 * Math.PI);
        if (normalized < 0) normalized += 2 * Math.PI;
        facingAngle = normalized;
    }

    public int distanceToSq(int tileX, int tileY) {
        Point tilePos = getTilePos();
        int dx = Math.abs(tileX - tilePos.x);
        int dy = Math.abs(tileY - tilePos.y);
        return dx*dx + dy*dy;
    }

    public abstract ItemStack getItemOnHand();

    public boolean isUsingItem() {
        return usingTicks > 0;
    }

    public void use() {
        if (getItemOnHand().getItem() instanceof UsableItem usable) {
            usingItem = getItemOnHand();
            usingTicks = 1;
            usable.use(this);
        }
    }

    public void whileUsing() {
        if (getItemOnHand().getItem() instanceof UsableItem usable) {
            usingTicks++;
            usable.whileUsing(this);
        }
    }

    public void releaseUsing() {
        if (usingTicks == 0) return;
        if (getItemOnHand().getItem() instanceof UsableItem usable) {
            usable.releaseUsing(this);
            usingTicks = 0;
            usingItem = new ItemStack();
        }
    }

    public void stopUsing() {
        usingTicks = 0;
        if (usingItem.getItem() instanceof UsableItem usableItemCast) {
            usableItemCast.stopUsing(this);
        }
        usingItem = new ItemStack();
    }

    public double getFacingAngle() {
        return facingAngle;
    }

    public ItemStack getProjectileForBow() {
        return new ItemStack("arrow", 1);
    }

    public World getWorld() {
        return world;
    }

}
