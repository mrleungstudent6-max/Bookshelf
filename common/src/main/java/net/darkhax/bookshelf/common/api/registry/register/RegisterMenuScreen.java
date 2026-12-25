package net.darkhax.bookshelf.common.api.registry.register;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.function.BiConsumer;

@SuppressWarnings("rawtypes")
public final class RegisterMenuScreen {

    private final BiConsumer<MenuType, ScreenFactory> registerFunc;

    public RegisterMenuScreen(BiConsumer<MenuType, ScreenFactory> registerFunc) {
        this.registerFunc = registerFunc;
    }

    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void bind(MenuType<? extends M> type, ScreenFactory<M, U> factory) {
        this.registerFunc.accept(type, factory);
    }

    @FunctionalInterface
    public interface ScreenFactory<T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> {
        U create(T menu, Inventory playerInv, Component title);
    }
}