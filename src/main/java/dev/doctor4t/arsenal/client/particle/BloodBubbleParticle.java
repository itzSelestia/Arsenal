package dev.doctor4t.arsenal.client.particle;

import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;

public class BloodBubbleParticle extends BillboardParticle {
    private final SpriteProvider sprites;

    public BloodBubbleParticle(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, SpriteProvider sprites) {
        super(world, x, y, z, vx, vy, vz, sprites.getFirst());
        this.sprites = sprites;
        this.updateSprite(sprites);
        this.scale *= 0.25f + this.random.nextFloat() * 0.5f;
    }

    @Override protected RenderType getRenderType() { return RenderType.PARTICLE_ATLAS_OPAQUE; }

    @Override public void tick() {
        this.updateSprite(this.sprites);
        this.lastX = this.x; this.lastY = this.y; this.lastZ = this.z;
        if (this.age++ >= this.maxAge) { this.markDead(); return; }
        this.velocityY = 0;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.ascending && this.y == this.lastY) { this.velocityX *= 1.1; this.velocityZ *= 1.1; }
    }

    public record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z, double vx, double vy, double vz, Random random) {
            return new BloodBubbleParticle(world, x, y, z, vx, vy, vz, sprites);
        }
    }
}
