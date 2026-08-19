package particle;

import java.awt.image.BufferedImage;

public class Particle {

    protected int worldX, worldY;
    protected int vx, vy;
    protected int ax, ay;
    protected BufferedImage img;
    protected BaseParticle base;
    protected int age, maxAge;
    protected int ticksPerFrame;
    protected BufferedImage[] animation;

    public Particle(int worldX, int worldY, int vx, int vy, BaseParticle base) {
        this.worldX = worldX;
        this.worldY = worldY;
        this.vx = vx;
        this.vy = vy;
        this.ax = 0;
        this.ay = 0;
        this.base = base;
        this.animation = base.animation();
        this.img = animation[0];
        this.ticksPerFrame = base.ticksPerFrame();
        this.maxAge = base.maxAge();
        this.age = 0;
    }
    public Particle(int worldX, int worldY, int vx, int vy, int ay, int ax, BaseParticle base) {
        this.worldX = worldX;
        this.worldY = worldY;
        this.vx = vx;
        this.vy = vy;
        this.ax = ax;
        this.ay = ay;
        this.base = base;
        this.animation = base.animation();
        this.img = animation[0];
        this.ticksPerFrame = base.ticksPerFrame();
        this.maxAge = base.maxAge();
        this.age = 0;
    }

    public void update(ParticleGroup group) {
        if (animation == null || img == null) return;
        if (age > maxAge) {
            animation = null;
            img = null;
            group.killParticle(this);
            return;
        }
        int absFrame = Math.floorMod(age, ticksPerFrame);
        int frame = Math.floorMod(absFrame, animation.length);
        img = animation[frame];
        vx += ax;
        vy += ay;
        worldX += vx;
        worldY += vy;
        age++;
    }



}
