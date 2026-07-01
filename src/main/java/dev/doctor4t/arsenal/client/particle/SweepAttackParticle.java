package dev.doctor4t.arsenal.client.particle;

import dev.doctor4t.arsenal.client.particle.type.SweepParticleType;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;

import java.awt.Color;

public class SweepAttackParticle extends BillboardParticle {
    private final SpriteProvider sprites;

    private SweepAttackParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites) {
        super(world, x, y, z, sprites.getFirst());
        this.sprites = sprites;
        this.maxAge = 4;
        this.scale = 1.0f;
        this.updateSprite(sprites);
    }

    @Override protected RenderType getRenderType() { return RenderType.PARTICLE_ATLAS_TRANSLUCENT; }
    @Override public void tick() {
        this.lastX = this.x; this.lastY = this.y; this.lastZ = this.z;
        if (this.age++ >= this.maxAge) this.markDead(); else this.updateSprite(this.sprites);
    }

    public record Factory(SpriteProvider sprites) implements ParticleFactory<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType particleType, ClientWorld world, double x, double y, double z, double vx, double vy, double vz, Random random) {
            SweepParticleType type = (SweepParticleType) particleType;
            SweepAttackParticle particle = new SweepAttackParticle(world, x, y, z, sprites);
            if (type.initialData != null) {
                Color color = new Color(type.initialData.color, true);
                particle.setColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f);
                particle.setAlpha(color.getAlpha() / 255f);
            }
            return particle;
        }
    }
}
