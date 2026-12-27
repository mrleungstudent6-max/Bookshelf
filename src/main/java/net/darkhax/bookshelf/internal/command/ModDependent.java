package net.darkhax.bookshelf.internal.command;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.moddiscovery.ModInfo;
import net.minecraftforge.forgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.VersionRange;

import java.util.ArrayList;
import java.util.List;

/**
 * A mod that depends on another mod.
 */
final class ModDependent {

    static final String PLATFORM = "Forge";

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
        return ModList.get().getModContainerById(modId).map(mod -> mod.getModInfo().getVersion().toString()).orElse("?");
    }

    static List<ModDependent> of(String modId) {
        final List<ModDependent> dependents = new ArrayList<>();
        ModList.get().getModContainerById(modId).map(mod -> mod.getModInfo().getVersion()).ifPresent(version -> {
            for (ModInfo mod : ModList.get().getMods()) {
                mod.getDependencies().stream().filter(dependency -> dependency.getModId().equals(modId)).findFirst().ifPresent(dependency -> {
                    final VersionRange range = dependency.getVersionRange();
                    final boolean anyVersion = !range.hasRestrictions() || range.equals(IModInfo.UNBOUNDED);
                    dependents.add(new ModDependent(mod.getDisplayName(), mod.getVersion().toString(), anyVersion ? "" : range.toString(), dependency.isMandatory(), anyVersion || range.containsVersion(version)));
                });
            }
        });
        return dependents;
    }
}
