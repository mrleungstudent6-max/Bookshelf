package net.darkhax.bookshelf.forge.impl.legacy;

import net.darkhax.bookshelf.common.api.registry.register.RegisterParticleProviders;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

/**
 * Handles client only legacy content that has no equivalent in the current system.
 */
public final class LegacyContentClient {

    public static void registerParticles(RegisterParticleProvidersEvent event) {
        LegacyContent.PROVIDERS.get().forEach(provider -> provider.registerParticleFactories(new RegisterParticleProviders(provider.contentNamespace(), (type, builder) -> event.registerSpriteSet(type, builder::build))));
    }

    private LegacyContentClient() {
    }
}
