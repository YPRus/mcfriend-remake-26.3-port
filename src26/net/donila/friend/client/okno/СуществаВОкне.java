/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import net.donila.friend.animation.SwingOverrideAccess;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.mixin.FallingBlockAccess;
import net.donila.friend.mixin.HangingAccess;
import net.donila.friend.mixin.ItemAgeAccess;
import net.donila.friend.mixin.OrbAccess;
import net.donila.friend.client.mixin.LivingEntityFlagAccessor;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

@Environment(value=EnvType.CLIENT)
public final class СуществаВОкне {
    private static final Int2ObjectOpenHashMap<Entity> КОПИИ = new Int2ObjectOpenHashMap();
    private static List<ОкноБориСущества.Существо> последние = List.of();
    private static final ArrayDeque<ОкноБориСущества> ЖДУТ = new ArrayDeque();

    private СуществаВОкне() {
    }

    static void принять(ОкноБориСущества пакет) {
        ЖДУТ.add(пакет);
        while (ЖДУТ.size() > 3) {
            ЖДУТ.poll();
        }
    }

    static void тик() {
        ОкноБориСущества пакет = ЖДУТ.poll();
        if (пакет != null) {
            СуществаВОкне.применитьПакет(пакет);
        }
    }

    private static void применитьПакет(ОкноБориСущества пакет) {
        Minecraft игра = Minecraft.getInstance();
        if (игра.level == null || !(игра.gui.screen() instanceof ОкноБориScreen)) {
            return;
        }
        IntOpenHashSet есть = new IntOpenHashSet();
        for (ОкноБориСущества.Существо с : пакет.кто()) {
            boolean новая;
            есть.add(с.номер());
            Entity копия = (Entity)КОПИИ.get(с.номер());
            boolean bl = новая = копия == null || копия.level() != игра.level || !BuiltInRegistries.ENTITY_TYPE.getKey(копия.getType()).equals(с.вид());
            if (новая) {
                копия = СуществаВОкне.сделать(с, игра.level);
                if (копия == null) {
                    КОПИИ.remove(с.номер());
                    continue;
                }
                КОПИИ.put(с.номер(), копия);
            }
            СуществаВОкне.применить(копия, с, новая);
        }
        КОПИИ.keySet().retainAll((IntCollection)есть);
        последние = пакет.кто();
    }

    private static Entity сделать(ОкноБориСущества.Существо с, ClientLevel мир) {
        if (с.профиль() != null) {
            return net.donila.friend.client.preview.PreviewIdentities.подготовить(new RemotePlayer(мир, с.профиль()));
        }
        EntityType вид = BuiltInRegistries.ENTITY_TYPE.getOptional(с.вид())
            .orElse(null);
        if (вид == null) return null;
        try {
            Entity копия = net.donila.friend.client.preview.PreviewIdentities.подготовить(вид.create((Level)мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST));
            if (копия instanceof FallingBlockEntity) {
                ((FallingBlockAccess)копия).mcfriend$блок(Block.stateById(с.особое()));
            } else if (копия instanceof HangingEntity) {
                ((HangingAccess)копия).mcfriend$сторона(Direction.from3DDataValue(с.особое()));
            } else if (копия instanceof ExperienceOrb) {
                ((OrbAccess)копия).mcfriend$опыт(с.особое());
            }
            return копия;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    private static void применить(Entity копия, ОкноБориСущества.Существо с, boolean новая) {
        if (копия instanceof LivingEntity) {
            LivingEntity живое = (LivingEntity)копия;
            for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < с.вещи().size(); ++i) {
                EquipmentSlot место = ОкноБориФигура.МЕСТА.get(i);
                ItemStack пришла = с.вещи().get(i);
                if (ItemStack.matches(живое.getItemBySlot(место), пришла)) continue;
                живое.setItemSlot(место, пришла.copy());
            }
        }
        SynchedEntityData.DataItem<?>[] мои = ((SynchedEntityDataAccess)копия.getEntityData()).mcfriend$все();
        ArrayList<SynchedEntityData.DataValue<?>> новые = new ArrayList<>();
        for (SynchedEntityData.DataValue<?> ч : с.числа()) {
            SynchedEntityData.DataItem<?> моё = ч.id() >= 0 && ч.id() < мои.length ? мои[ч.id()] : null;
            if (моё == null || моё.getAccessor().serializer() != ч.serializer() || СуществаВОкне.равны(моё.getValue(), ч.value())) continue;
            новые.add(ч);
        }
        if (!новые.isEmpty()) {
            копия.getEntityData().assignValues(новые);
        }
        копия.xOld = новая ? с.x() : копия.getX();
        копия.yOld = новая ? с.y() : копия.getY();
        копия.zOld = новая ? с.z() : копия.getZ();
        копия.yRotO = новая ? с.поворот() : копия.getYRot();
        копия.xRotO = новая ? с.наклон() : копия.getXRot();
        копия.setPos(с.x(), с.y(), с.z());
        копия.setYRot(с.поворот());
        копия.setXRot(с.наклон());
        копия.tickCount = с.тик();
        if (копия instanceof ItemEntity) {
            ItemEntity предмет = (ItemEntity)копия;
            ((ItemAgeAccess)предмет).mcfriend$возраст(с.тик());
        }
        if (копия instanceof LivingEntity) {
            LivingEntity живое = (LivingEntity)копия;
            живое.yBodyRotO = новая ? с.тело() : живое.yBodyRot;
            живое.yHeadRotO = новая ? с.голова() : живое.yHeadRot;
            живое.yBodyRot = с.тело();
            живое.yHeadRot = с.голова();
            живое.calculateEntityAnimation(false);
            ((net.donila.friend.animation.SwingOverrideAccess)живое).mcfriend$swingOverride(с.замах());
            ((LivingEntityFlagAccessor)живое).mcfriend$setLivingEntityFlag(2, !с.правой());
            живое.hurtTime = с.боль();
            живое.deathTime = с.смерть();
        }
    }

    private static boolean равны(Object было, Object пришло) {
        if (было instanceof ItemStack) {
            ItemStack а = (ItemStack)было;
            if (пришло instanceof ItemStack) {
                ItemStack б = (ItemStack)пришло;
                return ItemStack.matches(а, б);
            }
        }
        return Objects.equals(было, пришло);
    }

    static List<Entity> кого() {
        Minecraft игра = Minecraft.getInstance();
        ArrayList<Entity> кого = new ArrayList<Entity>();
        if (игра.level == null) {
            return кого;
        }
        for (ОкноБориСущества.Существо с : последние) {
            Entity само = игра.level.getEntity(с.номер());
            if (само != null && BuiltInRegistries.ENTITY_TYPE.getKey(само.getType()).equals(с.вид())) {
                кого.add(само);
                continue;
            }
            if (КОПИИ.get(с.номер()) == null) continue;
            кого.add((Entity)КОПИИ.get(с.номер()));
        }
        return кого;
    }

    static void очистить() {
        ЖДУТ.clear();
        ОкноБориScreen.забытьКуклу();
        КОПИИ.clear();
        последние = List.of();
    }
}
