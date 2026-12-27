package net.darkhax.bookshelf.internal.command;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModDependency;
import net.fabricmc.loader.api.metadata.ModMetadata;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * A mod that depends on another mod.
 */
final class ModDependent {

    static final String PLATFORM = "Fabric";

    final String name;
    final String version;

    /**
     * The versions of the other mod that are accepted. This is empty if any version is accepted.
     */
    final String versionRange;
    final boolean required;
    final boolean satisfied;

    private ModDependent(String name, String version, String versionRange, boolean required, boolean satisfied) {
        this.name = name;
        this.version = version;
        this.versionRange = versionRange;
        this.required = required;
        this.satisfied = satisfied;
    }

    static String version(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }

    static List<ModDependent> of(String modId) {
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
