package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.donila.friend.net.ЗаказДобычиПакет;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Prediction;
import net.minecraft.world.SimpleContainer;

/** Меню заказа: один слот, в который кладётся блок-образец, и число. */
public final class ЗаказДобычиМеню extends AbstractContainerMenu {
    public static final MenuType<ЗаказДобычиМеню> ТИП = net.donila.friend.okno.ПростыеМеню.зарегистрировать(
            McFriend.id("mine_order"), (id, твой, данные) -> new ЗаказДобычиМеню(id, твой));

    private final SimpleContainer образец = new SimpleContainer(1);
    private final BoryaEntity боря;

    public ЗаказДобычиМеню(int id, Inventory твой) {
        this(id, твой, null);
    }

    public ЗаказДобычиМеню(int id, Inventory твой, BoryaEntity боря) {
        super(ТИП, id);
        this.боря = боря;
        this.addSlot(new net.minecraft.world.inventory.Slot(this.образец, 0, 148, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof BlockItem;
            }
        });
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new net.minecraft.world.inventory.Slot(твой, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new net.minecraft.world.inventory.Slot(твой, i, 8 + i * 18, 142));
        }
        // Дуп-эксплойт (issue #5): раньше сюда копировался блок из главной руки
        // не снимая его — каждое открытие окна давало +1 предмет. Больше не копируем;
        // образец кладётся в слот вручную.
    }

    public boolean естьОбразец() {
        ItemStack s = this.образец.getItem(0);
        return !s.isEmpty() && s.getItem() instanceof BlockItem;
    }

    public String блок() {
        ItemStack s = this.образец.getItem(0);
        if (s.isEmpty() || !(s.getItem() instanceof BlockItem)) {
            return "stone";
        }
        return BuiltInRegistries.BLOCK.getKey(((BlockItem)s.getItem()).getBlock()).getPath();
    }

    @Override
    public boolean stillValid(Player игрок) {
        return this.боря == null || (игрок.isAlive() && !игрок.isSpectator() && игрок.distanceToSqr(this.боря) <= 64.0);
    }

    @Override
    public ItemStack quickMoveStack(Player игрок, int индекс) {
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player игрок) {
        if (!игрок.level().isClientSide() && !this.образец.getItem(0).isEmpty()) {
            игрок.getInventory().placeItemBackInInventory(this.образец.getItem(0), Prediction.SERVER_ONLY);
        }
        super.removed(игрок);
    }

    public static void заказать(ServerPlayer игрок, BoryaEntity боря, String блок, int надо, boolean отмена) {
        if (отмена) {
            боря.заказДобычи().сбросить();
        } else {
            боря.заказДобычи().начать(игрок.getUUID(), блок, надо);
        }
    }

    public static void register() {
        // Регистрация типа меню уже выполнена статическим полем ТИП.
    }
}
