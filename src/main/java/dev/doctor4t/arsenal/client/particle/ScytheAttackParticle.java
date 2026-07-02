package dev.doctor4t.arsenal.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;

public final class ScytheAttackParticle {
    private ScytheAttackParticle() {
    }

    public record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z,
                                       double vx, double vy, double vz, Random random) {
            return new SweepAttackParticle.Factory(this.sprites)
                    .createParticle(type, world, x, y, z, vx, vy, vz, random);
        }
    }
}
