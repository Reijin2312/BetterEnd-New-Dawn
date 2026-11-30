package org.betterx.betterend.client;

import org.betterx.betterend.particle.FireflyParticle;
import org.betterx.betterend.particle.InfusionMistParticle;
import org.betterx.betterend.particle.InfusionParticle;
import org.betterx.betterend.particle.ParticleBlackSpore;
import org.betterx.betterend.particle.ParticleGeyser;
import org.betterx.betterend.particle.ParticleGlowingSphere;
import org.betterx.betterend.particle.ParticleJungleSpore;
import org.betterx.betterend.particle.ParticleSnowflake;
import org.betterx.betterend.particle.ParticleSulphur;
import org.betterx.betterend.particle.ParticleTenaneaPetal;
import org.betterx.betterend.particle.PaticlePortalSphere;
import org.betterx.betterend.particle.SmaragdantParticle;
import org.betterx.betterend.registry.EndParticles;

import org.betterx.bclib.particles.ParticleFactoryRegistry;
import net.neoforged.neoforge.registries.RegisterEvent;

final class EndParticleProviders {
    private EndParticleProviders() {
    }

    static void register(RegisterEvent event) {
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.GLOWING_SPHERE, ParticleGlowingSphere.FactoryGlowingSphere::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.PORTAL_SPHERE, PaticlePortalSphere.FactoryPortalSphere::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.INFUSION, InfusionParticle.InfusionFactory::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.SULPHUR_PARTICLE, ParticleSulphur.FactorySulphur::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.GEYSER_PARTICLE, ParticleGeyser.FactoryGeyser::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.SNOWFLAKE, ParticleSnowflake.FactorySnowflake::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.AMBER_SPHERE, ParticleGlowingSphere.FactoryGlowingSphere::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.BLACK_SPORE, ParticleBlackSpore.FactoryBlackSpore::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.TENANEA_PETAL, ParticleTenaneaPetal.FactoryTenaneaPetal::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.JUNGLE_SPORE, ParticleJungleSpore.FactoryJungleSpore::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.FIREFLY, FireflyParticle.FireflyParticleFactory::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.SMARAGDANT, SmaragdantParticle.SmaragdantParticleFactory::new);
        ParticleFactoryRegistry.registerSpriteSet(event, EndParticles.INFUSION_MIST, InfusionMistParticle.FactoryInfusionMist::new);
        ParticleFactoryRegistry.registerSpriteSet(
                event,
                EndParticles.INFUSION_MIST_NORTH,
                sprites -> new InfusionMistParticle.FactoryInfusionMist(sprites, InfusionMistParticle.NORTH_RGB)
        );
    }
}
