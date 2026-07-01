package dev.doctor4t.arsenal.client.particle;

import net.minecraft.client.particle.ExplosionLargeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

public class ShockwaveParticle extends ExplosionLargeParticle {
    public ShockwaveParticle(ClientWorld world, double x, double y, double z, double size, SpriteProvider sprites) {
        super(world, x, y, z, size, sprites);
        this.maxAge = 8;
        this.scale = 8f;
        this.gravityStrength = 0;
        this.velocityX = this.velocityY = this.velocityZ = 0;
        this.setColor(1, 1, 1);
        this.setAlpha(0.5f);
        this.updateSprite(sprites);
    }

    @Override public float getSize(float tickDelta) {
        return this.scale * MathHelper.clamp((this.age + tickDelta) / this.maxAge, 0, 1);
    }

    @Override public void tick() {
        super.tick();
        this.setAlpha((float) MathHelper.lerp((float) this.age / this.maxAge, 0.5, 0));
    }

    public record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z, double vx, double vy, double vz, Random random) {
            return new ShockwaveParticle(world, x, y, z, vx, sprites);
        }
    }
}
