package net.donila.friend.okno;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.inventory.MenuType;

/**
 * 26.3 makes {@link MenuType}'s constructor private. Fabric API's
 * {@link ExtendedMenuType} is the supported replacement: it carries a small
 * payload codec, and Fabric's menu networking routes the open-screen packet
 * through that codec on both sides.
 */
public final class ПростыеМеню {
    private ПростыеМеню() {}

    public static <T extends AbstractContainerMenu> MenuType<T> зарегистрировать(
            Identifier имя, ExtendedMenuType.ExtendedFactory<T, Unit> фабрика) {
        return Registry.register(BuiltInRegistries.MENU, имя,
                new ExtendedMenuType<>(фабрика, StreamCodec.unit(Unit.INSTANCE)));
    }

    public static MenuProvider провайдер(Component имя, MenuConstructor конструктор) {
        return new ExtendedMenuProvider<Unit>() {
            @Override
            public Component getDisplayName() {
                return имя;
            }

            @Override
            public Unit getScreenOpeningData(ServerPlayer игрок) {
                return Unit.INSTANCE;
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory инвентарь, Player игрок) {
                return конструктор.createMenu(id, инвентарь, игрок);
            }
        };
    }
}
