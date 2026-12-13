/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import com.mojang.datafixers.util.Pair;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.ОкноБори;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.Slot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;

public final class BoryaBag
extends AbstractContainerMenu {
    public static final MenuType<BoryaBag> ТИП = net.donila.friend.okno.ПростыеМеню.зарегистрировать(
            McFriend.id("borya_bag"), (id, твой, данные) -> new BoryaBag(id, твой));
    static final int МЕШОК = 27;
    public static final int РУКА = 27;
    public static final int БРОНЯ = 28;
    public static final int ЯЧЕЙКИ = 32;
    public static final int БОРИНЫХ = 42 + МешокБори.ЗАПАСНЫЕ.length;
    public static final int РУКА_X = -30;
    public static final int РУКА_Y = 18;
    public static final int БРОНЯ_Y = 48;
    public static final int РЯДОВ = 5;
    private final Container мешок;
    private final BoryaEntity чей;
    private static final Identifier[] СИЛУЭТ_БРОНИ = new Identifier[]{InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};

    public static void register() {
        AttackEntityCallback.EVENT.register((игрок, мир, рука, кто, попал) -> {
            if (кто instanceof BoryaEntity && BoryaBag.можно(игрок) && !миромКлиент(мир)) {
                BoryaBag.открыть(игрок, (BoryaEntity)кто);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        // Shift + ПКМ по Боре — окно заказа добычи (обычный ПКМ — диалог/ followers).
        UseEntityCallback.EVENT.register((игрок, мир, рука, кто, удар) -> {
            if (!(кто instanceof BoryaEntity боря) || !игрок.isShiftKeyDown() || игрок.isSpectator()) {
                return InteractionResult.PASS;
            }
            if (игрок instanceof ServerPlayer серверный) {
                if (!боря.доступен(игрок)) {
                    return InteractionResult.FAIL;
                }
                игрок.openMenu(net.donila.friend.okno.ПростыеМеню.провайдер(
                    Component.literal(net.donila.friend.talk.Язык.т("Заказ добычи Боре",
                            net.donila.friend.talk.Язык.английский(серверный.clientInformation().language()))),
                    (id, твой, игрок2) -> new ЗаказДобычиМеню(id, твой, боря)));
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static boolean миромКлиент(net.minecraft.world.level.Level мир) {
        return мир.isClientSide();
    }

    public static boolean можно(Player игрок) {
        // Раньше мешок открывался только в креативе. Теперь Shift+ЛКМ
        // работает и в выживании — distance проверяется в canUse().
        return игрок.isShiftKeyDown() && !игрок.isSpectator();
    }

    public static void открыть(Player игрок, BoryaEntity боря) {
        if (!боря.доступен(игрок)) {
            return;
        }
        игрок.openMenu(net.donila.friend.okno.ПростыеМеню.провайдер(
                Component.literal("Мешок Бори"),
                (id, твой, кто) -> new BoryaBag(id, твой, боря)));
    }

    public BoryaBag(int id, Inventory твой) {
        this(id, твой, (Container)new МешокБори(), (Container)new SimpleContainer(1), new ОкноБори.Броня(null), null);
    }

    public BoryaBag(int id, Inventory твой, BoryaEntity боря) {
        this(id, твой, боря.bag(), new Рука(боря), new ОкноБори.Броня(боря), боря);
    }

    private BoryaBag(int id, Inventory твой, Container мешок, Container рука, Container броня, BoryaEntity боря) {
        super(ТИП, id);
        int i;
        int i2;
        this.мешок = мешок;
        this.чей = боря;
        мешок.startOpen((ContainerUser)твой.player);
        for (int ряд = 0; ряд < 3; ++ряд) {
            for (i2 = 0; i2 < 9; ++i2) {
                this.addSlot(new Slot(мешок, i2 + ряд * 9, 8 + i2 * 18, 18 + ряд * 18));
            }
        }
        this.addSlot(new Slot(рука, 0, -30, 18));
        for (i = 0; i < 4; ++i) {
            this.addSlot(new Своё(броня, i, -30, 48 + i * 18, СИЛУЭТ_БРОНИ[i]));
        }
        for (i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            this.addSlot(new Своё(мешок, МешокБори.В_ОКНЕ[i], 8 + i * 18, 72, МешокБори.контур(МешокБори.В_ОКНЕ[i])));
        }
        this.addSlot(new Своё(мешок, 35, 8, 90, МешокБори.контур(35)));
        this.addSlot(new Своё(мешок, 36, 26, 90, МешокБори.контур(36)));
        for (i = 0; i < МешокБори.ЗАПАСНЫЕ.length; ++i) {
            this.addSlot(new Своё(мешок, МешокБори.ЗАПАСНЫЕ[i], 8 + (2 + i) * 18, 90, МешокБори.контур(МешокБори.ЗАПАСНЫЕ[i])));
        }
        int вниз = 18;
        for (int ряд = 0; ряд < 3; ++ряд) {
            for (int i3 = 0; i3 < 9; ++i3) {
                this.addSlot(new Slot((Container)твой, i3 + ряд * 9 + 9, 8 + i3 * 18, 103 + вниз + ряд * 18));
            }
        }
        for (i2 = 0; i2 < 9; ++i2) {
            this.addSlot(new Slot((Container)твой, i2, 8 + i2 * 18, 161 + вниз));
        }
    }

    public ItemStack quickMoveStack(Player player, int slot) {
        Slot slot2 = (Slot)this.slots.get(slot);
        if (slot2 == null || !slot2.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack s = slot2.getItem();
        ItemStack было = s.copy();
        if (slot < БОРИНЫХ ? !this.moveItemStackTo(s, БОРИНЫХ, this.slots.size(), true) : !this.moveItemStackTo(s, 0, 27, false)) {
            return ItemStack.EMPTY;
        }
        if (s.isEmpty()) {
            slot2.set(ItemStack.EMPTY);
        } else {
            slot2.setChanged();
        }
        return было;
    }

    public boolean stillValid(Player player) {
        return this.чей == null || this.чей.isAlive() && this.чей.доступен(player)
                && player.distanceToSqr(this.чей) <= 64.0 && !player.isSpectator();
    }

    public void removed(Player player) {
        super.removed(player);
        this.мешок.stopOpen((ContainerUser)player);
    }

    private static final class Рука
    implements Container {
        private final BoryaEntity боря;

        Рука(BoryaEntity боря) {
            this.боря = боря;
        }

        public int getContainerSize() {
            return 1;
        }

        public boolean isEmpty() {
            return this.боря.getMainHandItem().isEmpty();
        }

        public ItemStack getItem(int slot) {
            return this.боря.getMainHandItem();
        }

        public ItemStack removeItem(int slot, int amount) {
            ItemStack вРуке = this.боря.getMainHandItem();
            if (вРуке.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack взял = вРуке.split(amount);
            if (вРуке.isEmpty()) {
                this.боря.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
            return взял;
        }

        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack вРуке = this.боря.getMainHandItem();
            this.боря.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return вРуке;
        }

        public void setItem(int slot, ItemStack stack) {
            this.боря.setItemInHand(InteractionHand.MAIN_HAND, stack);
            this.боря.setDropChance(EquipmentSlot.MAINHAND, 2.0f);
        }

        public void setChanged() {
        }

        public boolean stillValid(Player player) {
            return true;
        }

        public void clearContent() {
            this.боря.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
    }

    private static final class Своё
    extends Slot {
        private final Identifier контур;

        Своё(Container ящик, int место, int x, int y, Identifier контур) {
            super(ящик, место, x, y);
            this.контур = контур;
        }

        public boolean mayPlace(ItemStack stack) {
            return this.container.canPlaceItem(this.getContainerSlot(), stack);
        }

        public Identifier getNoItemIcon() {
            return this.контур;
        }
    }
}

