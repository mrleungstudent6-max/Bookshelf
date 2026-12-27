package net.darkhax.bookshelf.impl.util;

import net.darkhax.bookshelf.api.ModDependent;
import net.darkhax.bookshelf.api.PhysicalSide;
import net.darkhax.bookshelf.api.util.IPlatformHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModDependency;
import net.fabricmc.loader.api.metadata.ModMetadata;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public class PlatformHelperFabric implements IPlatformHelper {

    @Override
    public Path getGamePath() {

        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public Path getConfigPath() {

        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isModLoaded(String modId) {

        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public PhysicalSide getPhysicalSide() {

        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT ? PhysicalSide.CLIENT : PhysicalSide.SERVER;
    }

    @Override
    public String getModName(String modId) {

        return FabricLoader.getInstance().getModContainer(modId).map(mod -> mod.getMetadata().getName()).orElse(modId);
    }

    @Override
    public String getPlatformName() {

        return "Fabric";
    }

    @Override
    public String getModVersion(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }

    @Override
    public List<ModDependent> getDependents(String modId) {
        final List<ModDependent> dependents = new ArrayList<>();
        FabricLoader.getInstance().getModContainer(modId).map(mod -> mod.getMetadata().getVersion()).ifPresent(version -> {
            for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
                final ModMetadata meta = mod.getMetadata();
                if (!add(dependents, meta, meta.getDepends(), modId, version, true) && !add(dependents, meta, meta.getRecommends(), modId, version, false)) {
                    add(dependents, meta, meta.getSuggests(), modId, version, false);
                }
            }
        });
        return dependents;
    }

    private static boolean add(List<ModDependent> dependents, ModMetadata meta, Collection<ModDependency> dependencies, String modId, Version version, boolean required) {
        for (ModDependency dependency : dependencies) {
            if (dependency.getModId().equals(modId)) {
                final Set<String> versions = dependency.getVersionRequirements().stream().map(Object::toString).collect(Collectors.toCollection(TreeSet::new));
                final String range = versions.contains("*") ? "" : String.join(" || ", versions);
                dependents.add(new ModDependent(meta.getName(), meta.getVersion().getFriendlyString(), range, required, dependency.matches(version)));
                return true;
            }
        }
        return false;
    }
}
