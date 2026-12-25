package net.darkhax.bookshelf.neoforge.impl.util;

import net.darkhax.bookshelf.common.api.ModDependent;
import net.darkhax.bookshelf.common.api.ModEntry;
import net.darkhax.bookshelf.common.api.PhysicalSide;
import net.darkhax.bookshelf.common.api.function.CachedSupplier;
import net.darkhax.bookshelf.common.api.registry.register.MenuRegister;
import net.darkhax.bookshelf.common.api.util.IPlatformHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class NeoForgePlatformHelper implements IPlatformHelper {

    private static final Supplier<Set<ModEntry>> LOADED_MODS = CachedSupplier.cache(() -> ModList.get().getMods().stream().map(mod -> new ModEntry(mod.getModId(), mod.getDisplayName(), mod.getDescription(), mod.getVersion().toString())).collect(Collectors.toSet()));

    @Override
    public Path getGamePath() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public Path getConfigPath() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public Path getModsPath() {
        return FMLPaths.MODSDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public PhysicalSide getPhysicalSide() {
        return FMLEnvironment.dist.isClient() ? PhysicalSide.CLIENT : PhysicalSide.SERVER;
    }

    @Override
    public Set<ModEntry> getLoadedMods() {
        return LOADED_MODS.get();
    }

    @Override
    public boolean isTestingEnvironment() {
        return GameTestHooks.isGametestEnabled();
    }

    @Override
    public String getName() {
        return "NeoForge";
    }

    @Override
    public List<ModDependent> getDependents(String modId) {
        final ArtifactVersion version = ModList.get().getModContainerById(modId).orElseThrow().getModInfo().getVersion();
        final List<ModDependent> dependents = new ArrayList<>();
        for (IModInfo mod : ModList.get().getMods()) {
            mod.getDependencies().stream().filter(dep -> dep.getModId().equals(modId)).findFirst().ifPresent(dep -> {
                final VersionRange range = dep.getVersionRange();
                final boolean anyVersion = !range.hasRestrictions() || range.equals(IModInfo.UNBOUNDED);
                dependents.add(new ModDependent(new ModEntry(mod.getModId(), mod.getDisplayName(), mod.getDescription(), mod.getVersion().toString()), anyVersion ? "" : range.toString(), dep.getType() == IModInfo.DependencyType.REQUIRED, anyVersion || range.containsVersion(version)));
            });
        }
        return dependents;
    }

    @Override
    public <T extends AbstractContainerMenu> void unsafeRegisterMenu(ResourceLocation id, MenuRegister.ClientMenuFactory<T> clientFactory) {
        Registry.register(BuiltInRegistries.MENU, id, new MenuType<>(clientFactory::create, FeatureFlags.VANILLA_SET));
    }
}
