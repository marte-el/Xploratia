package particle;

import java.awt.image.BufferedImage;

public record BaseParticle(int maxAge, int ticksPerFrame, BufferedImage[] animation) {

}
