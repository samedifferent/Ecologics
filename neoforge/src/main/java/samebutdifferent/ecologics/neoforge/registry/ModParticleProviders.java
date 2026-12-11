package samebutdifferent.ecologics.neoforge.registry;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import samebutdifferent.ecologics.Ecologics;
import samebutdifferent.ecologics.client.MapleSapParticle;
import samebutdifferent.ecologics.registry.ModParticleTypes;

public class ModParticleProviders 
{
	public static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(Ecologics.MOD_ID);
    
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> DRIPPING_MAPLE_SAP_PARTICLE_PROVIDER = PARTICLE_PROVIDERS.registerSpriteRegistration(DeferredHolder.createCommon(ModParticleTypes.DRIPPING_MAPLE_SAP_KEY), MapleSapParticle.Provider::new);
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> FALLING_MAPLE_SAP_PARTICLE_PROVIDER = PARTICLE_PROVIDERS.registerSpriteRegistration(DeferredHolder.createCommon(ModParticleTypes.FALLING_MAPLE_SAP_KEY), MapleSapParticle.Provider::new);
}
