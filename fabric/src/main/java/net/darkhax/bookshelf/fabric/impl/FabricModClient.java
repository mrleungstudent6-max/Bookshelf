package net.darkhax.bookshelf.fabric.impl;

import net.darkhax.bookshelf.common.api.registry.register.RegisterParticleProviders;
import net.darkhax.bookshelf.common.api.service.Services;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;

public class FabricModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        final ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
        Services.CONTENT_PROVIDERS.get().forEach(provider -> provider.registerParticleFactories(new RegisterParticleProviders(provider.contentNamespace(), (type, builder) -> registry.register(type, builder::build))));
    }
}