package particle;

import java.util.List;

public abstract class BaseParticleGroup {
    final List<BaseParticle> particles;

    public BaseParticleGroup(List<BaseParticle> particles) {
        this.particles = particles;
    }

}
