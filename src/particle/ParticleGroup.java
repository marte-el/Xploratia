package particle;

import java.util.List;

public class ParticleGroup {
    List<Particle> particles;


    public ParticleGroup(List<Particle> particles) {
        this.particles = particles;
    }

    public void update() {
        for (Particle p : particles) {
            p.update(this);
        }
    }

    public void killParticle(Particle particle) {
        particles.remove(particle);
    }


}
