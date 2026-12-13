/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.core.NonNullList;

public final class ОкноБори
extends AbstractContainerMenu {
    public static final MenuType<ОкноБори> ТИП = ПростыеМеню.зарегистрировать(
            McFriend.id("borya_window"), (id, твой, данные) -> new ОкноБори(id, твой));
    public static final int БОРИНЫХ = 12;
    public static final int ПЕРВАЯ_БРОНЯ = 8;
    public static final EquipmentSlot[] БРОНЯ = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final BoryaEntity чей;

    public ОкноБори(int id, Inventory твой) {
        this(id, (Container)new МешокБори(), new Броня(null), null);
    }

    public ОкноБори(int id, Inventory твой, BoryaEntity боря) {
        this(id, боря.bag(), new Броня(боря), боря);
    }

    private ОкноБори(int id, Container мешок, Container броня, BoryaEntity боря) {
        super(ТИП, id);
        int i;
        this.чей = боря;
        for (i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            this.addSlot(new Смотреть(мешок, МешокБори.В_ОКНЕ[i]));
        }
        for (i = 0; i < БРОНЯ.length; ++i) {
            this.addSlot(new Смотреть(броня, i));
        }
    }

    public BoryaEntity чей() {
        return this.чей;
    }

    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    public void clicked(int slotIndex, int button, ContainerInput actionType, Player player) {
    }

    public boolean stillValid(Player player) {
        return this.чей == null || this.чей.isAlive() && !this.чей.isRemoved() && this.чей.доступен(player);
    }

    public static final class Броня
    implements Container {
        private final BoryaEntity боря;
        private final NonNullList<ItemStack> у_клиента = NonNullList.withSize(4, ItemStack.EMPTY);

        public Броня(BoryaEntity боря) {
            this.боря = боря;
        }

        public int getContainerSize() {
            return 4;
        }

        public boolean isEmpty() {
            for (int i = 0; i < 4; ++i) {
                if (this.getItem(i).isEmpty()) continue;
                return false;
            }
            return true;
        }

        public ItemStack getItem(int slot) {
            return this.боря == null ? (ItemStack)this.у_клиента.get(slot) : this.боря.getItemBySlot(БРОНЯ[slot]);
        }

        public ItemStack removeItem(int slot, int amount) {
            ItemStack там = this.getItem(slot);
            if (там.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack взял = там.split(amount);
            if (там.isEmpty()) {
                this.setItem(slot, ItemStack.EMPTY);
            }
            return взял;
        }

        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack там = this.getItem(slot);
            this.setItem(slot, ItemStack.EMPTY);
            return там;
        }

        public void setItem(int slot, ItemStack stack) {
            if (this.боря == null) {
                this.у_клиента.set(slot, stack);
                return;
            }
            // Раньше слоты брони в окне надевали что угодно: подарок
            // проверял навык, а ручная вставка — нет. Не даём обойти
            // дерево «Бой» через инвентарь.
            if (!stack.isEmpty() && !Снаряжение.умеетБроню(stack)) {
                Toss.подНоги((net.minecraft.world.entity.LivingEntity)this.боря, stack, this.боря.position());
                return;
            }
            this.боря.setItemSlot(БРОНЯ[slot], stack);
        }

        public boolean canPlaceItem(int slot, ItemStack stack) {
            net.minecraft.world.entity.EquipmentSlot в = net.donila.friend.item.ItemKinds.armorSlot(stack);
            if (в == null || в != БРОНЯ[slot]) {
                return false;
            }
            // На клиенте навыки может ещё не синхронизировать — решает сервер.
            return this.боря == null || Снаряжение.умеетБроню(stack);
        }

        public int getMaxStackSize() {
            return 1;
        }

        public void setChanged() {
        }

        public boolean stillValid(Player player) {
            return true;
        }

        public void clearContent() {
            for (int i = 0; i < 4; ++i) {
                this.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    private static final class Смотреть
    extends Slot {
        Смотреть(Container ящик, int место) {
            super(ящик, место, 0, 0);
        }

        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        public boolean mayPickup(Player Player) {
            return false;
        }
    }
}

