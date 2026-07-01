package dev.doctor4t.arsenal.client.particle;

import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;

public class ScytheAttackParticle extends BillboardParticle {
    private final SpriteProvider sprites;

    private ScytheAttackParticle(ClientWorld world, double x, double y, double z, double size, SpriteProvider sprites) {
        super(world, x, y, z, sprites.getFirst());
        this.sprites = sprites;
        this.maxAge = 4;
        float color = this.random.nextFloat() * 0.6f + 0.4f;
        this.setColor(color, color, color);
        this.scale = 1.0f - (float) size * 0.5f;
        this.updateSprite(sprites);
    }

    @Override protected int getBrightness(float tint) { return 15728880; }
    @Override protected RenderType getRenderType() { return RenderType.PARTICLE_ATLAS_OPAQUE; }
    @Override public void tick() {
        this.lastX = this.x; this.lastY = this.y; this.lastZ = this.z;
        if (this.age++ >= this.maxAge) this.markDead(); else this.updateSprite(this.sprites);
    }

    public record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType type, ClientWorld world, double x, double y, double z, double vx, double vy, double vz, Random random) {
            return new ScytheAttackParticle(world, x, y, z, vx, sprites);
        }
    }
}
