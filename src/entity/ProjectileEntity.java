package entity;

import main.Main;
import world.World;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class ProjectileEntity extends Entity {

    double speed;
    public int speedX, speedY;
    double angleInRad;
    LivingEntity thrower;
    boolean moving;
    BufferedImage rotatedMovingImage, rotatedFloorImage;
    double baseDamage;

    public ProjectileEntity(World world, String name, LivingEntity thrower, Dimension hitHitboxSize, Dimension colHitboxSize) {
        super(world, name);
        this.thrower = thrower;
        this.hitHitbox.setBounds(-hitHitboxSize.width/2, -hitHitboxSize.height/2, hitHitboxSize.width, hitHitboxSize.height);
        this.colHitbox.setBounds(-colHitboxSize.width/2, -colHitboxSize.height/2, colHitboxSize.width, colHitboxSize.height);
        moving = true;
    }

    @Override
    public void update() {
        if (!moving) {
            return;
        }
        speedX = (int) (Math.cos(angleInRad) * speed);
        speedY = (int) (Math.sin(angleInRad) * speed);
        Main.gamePanel.colChecker.moveProjectileWithCol(this);
        LivingEntity objective = Main.gamePanel.colChecker.projectileHasCollided(this);
        if (objective != null) {
            onHit(objective);
        }
        if (speed <= 2) moving = false;
    }

    public abstract void setImagesByAngle();

    public void onHit(LivingEntity objective) {
        objective.damageEntity(thrower, baseDamage + speed/2);
        world.removeEntity(this);
    }

    public void setBaseDamage(double baseDamage) {
        this.baseDamage = baseDamage;
    }

    public void setSpeed(double speed, double angleInRad) {
        this.speed = speed;
        this.angleInRad = angleInRad;
    }
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public LivingEntity getThrower() {
        return thrower;
    }

}
