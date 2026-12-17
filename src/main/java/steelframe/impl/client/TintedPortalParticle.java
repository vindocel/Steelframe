package steelframe.impl.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ReversePortalParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.RandomSource;

/**
 * The reverse portal particle recolored (from Dimensional Flux): the vanilla particle's shape, size, motion and random
 * brightness, in the color given with the particle (the blue of the shard ore).
 */
public record TintedPortalParticle(SpriteSet sprites) implements ParticleProvider<ColorParticleOption> {

    //? if >=26.1 {
    @Override
    public Particle createParticle(ColorParticleOption options, ClientLevel level, double x, double y, double z,
                                   double xd, double yd, double zd, RandomSource random) {
        ReversePortalParticle particle = new ReversePortalParticle(level, x, y, z, xd, yd, zd, sprites.get(random));
        float brightness = random.nextFloat() * 0.6F + 0.4F;
        particle.setColor(options.getRed() * brightness, options.getGreen() * brightness, options.getBlue() * brightness);
        return particle;
    }
    //?} else {
    /*@Override
    public Particle createParticle(ColorParticleOption options, ClientLevel level, double x, double y, double z,
                                   double xd, double yd, double zd) {
        ReversePortalParticle particle = new TintedReversePortal(level, x, y, z, xd, yd, zd);
        particle.pickSprite(sprites);
        float brightness = level.random.nextFloat() * 0.6F + 0.4F;
        particle.setColor(options.getRed() * brightness, options.getGreen() * brightness, options.getBlue() * brightness);
        return particle;
    }

    private static final class TintedReversePortal extends ReversePortalParticle {
        TintedReversePortal(ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            super(level, x, y, z, xd, yd, zd);
        }
    }
    *///?}
}
