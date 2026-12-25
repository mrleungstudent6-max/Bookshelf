package net.darkhax.bookshelf.neoforge.impl;

import net.darkhax.bookshelf.common.api.registry.register.RegisterParticleProviders;
import net.darkhax.bookshelf.common.api.service.Services;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Handles client only content from the old system that has no equivalent in the current system.
 */
public final class NeoForgeModClient {

    public static void registerParticles(RegisterParticleProvidersEvent event) {
        Services.CONTENT_PROVIDERS.get().forEach(provider -> provider.registerParticleFactories(new RegisterParticleProviders(provider.contentNamespace(), (type, builder) -> event.registerSpriteSet(type, builder::build))));
    }

    private NeoForgeModClient() {
    }
}
