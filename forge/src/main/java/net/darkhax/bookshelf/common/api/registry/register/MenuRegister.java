package net.darkhax.bookshelf.common.api.registry.register;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public record MenuRegister(String owner) {

    public void add(String path, ClientMenuFactory<? extends AbstractContainerMenu> clientFactory) {
        this.add(ResourceLocation.fromNamespaceAndPath(this.owner, path), clientFactory);
    }

    public void add(ResourceLocation id, ClientMenuFactory<? extends AbstractContainerMenu> clientFactory) {
        Registry.register(BuiltInRegistries.MENU, id, new MenuType<>(clientFactory::create, FeatureFlags.VANILLA_SET));
    }

    public interface ClientMenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory playerInventory);
    }
}
