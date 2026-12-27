package net.darkhax.bookshelf.impl.util;

import net.darkhax.bookshelf.api.ModDependent;
import net.darkhax.bookshelf.api.PhysicalSide;
import net.darkhax.bookshelf.api.util.IPlatformHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.VersionRange;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PlatformHelperForge implements IPlatformHelper {

    @Override
    public Path getGamePath() {

        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public Path getConfigPath() {

        return FMLPaths.CONFIGDIR.get();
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
    public String getModName(String modId) {

        return ModList.get().getModContainerById(modId).map(mod -> mod.getModInfo().getDisplayName()).orElse(modId);
    }

    @Override
    public String getPlatformName() {

        return "Forge";
    }

    @Override
    public String getModVersion(String modId) {
        return ModList.get().getModContainerById(modId).map(mod -> mod.getModInfo().getVersion().toString()).orElse("?");
    }

    @Override
    public List<ModDependent> getDependents(String modId) {
        final List<ModDependent> dependents = new ArrayList<>();
        ModList.get().getModContainerById(modId).map(mod -> mod.getModInfo().getVersion()).ifPresent(version -> {
            for (IModInfo mod : ModList.get().getMods()) {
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
