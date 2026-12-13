/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ПробаПодарка;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Инструменты;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Рыба;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public final class Броски {
    public static final double ПОРОГ = 0.65;
    static final double ОСНОВА = -3.0;
    static final double ВЗГЛЯД = 2.5;
    static final double БЛИЗКО = 1.5;
    static final double УПАЛА = 1.5;
    static final double СТОЯЛ = 1.0;
    static final double УГОЛ_ДА = 15.0;
    static final double УГОЛ_НЕТ = 60.0;
    static final double ДАЛЬ_ДА = 3.0;
    static final double ДАЛЬ_НЕТ = 8.0;
    static final double УПАЛА_ДА = 1.5;
    static final double УПАЛА_НЕТ = 3.5;
    static final double СКОРОСТЬ_ДА = 1.0;
    static final double СКОРОСТЬ_НЕТ = 5.0;
    static final double ЗАМЕЧАЕТ = 16.0;
    static final int ЛЕЧЬ_ДОЛЬШЕ = 30;
    static final int ГЛЯНУТЬ = 20;
    static final double ЗАБЫТЬ_ДАЛЬ = 24.0;
    static final int ЗАБЫТЬ_ПОСЛЕ = 6000;
    static final int СЛЕД = 6;
    private final Map<UUID, Бросок> все = new LinkedHashMap<UUID, Бросок>();
    private final Map<UUID, ArrayDeque<Vec3>> следы = new HashMap<UUID, ArrayDeque<Vec3>>();

    public void тик(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        long сейчас = мир.getGameTime();
        for (Player ты : мир.players()) {
            ArrayDeque след = this.следы.computeIfAbsent(ты.getUUID(), u -> new ArrayDeque());
            if ((double)ты.distanceTo((Entity)who) > 32.0) {
                след.clear();
                continue;
            }
            след.addLast(ты.position());
            while (след.size() > 6) {
                след.removeFirst();
            }
        }
        for (ItemEntity e : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(16.0), в -> в.isAlive() && в.getAge() <= 2 && в.getOwner() instanceof Player)) {
            Поесть поесть;
            Player ты;
            Entity entity;
            if (this.все.containsKey(e.getUUID()) || !((entity = e.getOwner()) instanceof Player) || (ты = (Player)entity).isSpectator()) continue;
            Суд суд = Броски.просьба(who, e.getItem(), сейчас) ? Суд.ПРОСЬБА : Суд.ЛЕТИТ;
            this.все.put(e.getUUID(), new Бросок(e, ты, Броски.угол(ты, (Entity)who), ты.distanceTo((Entity)who), this.скорость(ты), суд, сейчас));
            if (суд != Суд.ПРОСЬБА) continue;
            Task task = who.tasks().current();
            boolean ищет = task instanceof Поесть && !(поесть = (Поесть)task).просит() && поесть.ищетСебе(who);
            McFriend.LOGGER.info("Боря: {} от тебя — {}, беру без суда", e.getItem().getHoverName().getString(), (ищет ? "голоден, ищу еду" : "это я сам просил"));
        }
        Iterator<Map.Entry<UUID, Бросок>> it = this.все.entrySet().iterator();
        while (it.hasNext()) {
            boolean легла;
            Бросок б = it.next().getValue();
            ItemEntity e = б.вещь;
            if (!e.isAlive() || e.level() != мир || (double)e.distanceTo((Entity)who) > 24.0 || e.getAge() > 6000) {
                it.remove();
                continue;
            }
            if (б.суд != Суд.ЛЕТИТ || !(легла = e.onGround() || e.isInWater() || e.getAge() > 5 && e.getDeltaMovement().lengthSqr() < 4.0E-4 || e.getAge() >= 30 || !e.hasPickUpDelay())) continue;
            this.судить(who, б, сейчас);
        }
    }

    private void судить(BoryaEntity who, Бросок б, long сейчас) {
        double dx = б.вещь.getX() - who.getX();
        double dz = б.вещь.getZ() - who.getZ();
        б.упала = Math.sqrt(dx * dx + dz * dz);
        double взгляд = 2.5 * Броски.доля(б.угол, 15.0, 60.0);
        double близко = 1.5 * Броски.доля(б.даль, 3.0, 8.0);
        double рядом = 1.5 * Броски.доля(б.упала, 1.5, 3.5);
        double стоял = 1.0 * Броски.доля(б.скорость, 1.0, 5.0);
        б.процент = 1.0 / (1.0 + Math.exp(-(-3.0 + взгляд + близко + рядом + стоял)));
        б.суд = б.процент >= 0.65 ? Суд.ПОДАРОК : Суд.МУСОР;
        б.судилВ = сейчас;
        String что = б.вещь.getItem().getHoverName().getString();
        McFriend.LOGGER.info("Боря: {} — {} {}% (повёрнут {}°, ты в {} бл, легла в {} бл, шёл {} бл/с)", new Object[]{что, б.суд == Суд.ПОДАРОК ? "подарок" : "мусор, не беру", Math.round(б.процент * 100.0), String.format(Locale.ROOT, "%.0f", б.угол), String.format(Locale.ROOT, "%.1f", б.даль), String.format(Locale.ROOT, "%.1f", б.упала), String.format(Locale.ROOT, "%.1f", б.скорость)});
        if (who.entityTags().contains("mcfriend.proba_podarka")) {
            ПробаПодарка.сказать(б.кто, что, б.процент, б.суд == Суд.ПОДАРОК, б.угол, взгляд, б.даль, близко, б.упала, рядом, б.скорость, стоял);
        }
    }

    static boolean просьба(BoryaEntity who, ItemStack s, long сейчас) {
        Поесть поесть;
        Task task;
        if (s.has(DataComponents.FOOD) && ((task = who.tasks().current()) instanceof Поесть && ((поесть = (Поесть)task).просит() || поесть.ищетСебе(who) && Поесть.можноИзРук(s)) || who.голод().кусочекЖдёт(сейчас))) {
            return true;
        }
        if (s.typeHolder().is(ItemTags.AXES) && Инструменты.ждётТопор(who)) {
            return true;
        }
        if (who.запасДерева().просит(who, s) || who.запасЖелеза().просит(who, s)) {
            return true;
        }
        if (who.снаряжение().ждёт() && (who.снаряжение().ждётБроню() ? net.donila.friend.item.ItemKinds.humanoidArmor(s) : s.typeHolder().is(ItemTags.SWORDS))) {
            return true;
        }
        return Рыба.рыба(s) && who.рыба().ждёт(сейчас);
    }

    static double угол(Player ты, Entity к) {
        double dz;
        double dx = к.getX() - ты.getX();
        if (dx * dx + (dz = к.getZ() - ты.getZ()) * dz < 1.0E-4) {
            return 0.0;
        }
        double надо = Math.toDegrees(Math.atan2(-dx, dz));
        return Math.abs(Mth.wrapDegrees((double)((double)ты.getYRot() - надо)));
    }

    double скорость(Player ты) {
        ArrayDeque<Vec3> след = this.следы.get(ты.getUUID());
        if (след == null || след.size() < 2) {
            return 0.0;
        }
        Vec3 было = след.peekFirst();
        Vec3 стало = след.peekLast();
        double dx = стало.x - было.x;
        double dz = стало.z - было.z;
        return Math.sqrt(dx * dx + dz * dz) * 20.0 / (double)(след.size() - 1);
    }

    static double доля(double x, double да, double нет) {
        return Mth.clamp((double)((нет - x) / (нет - да)), (double)0.0, (double)1.0);
    }

    public boolean мусор(ItemEntity e) {
        Бросок б = this.все.get(e.getUUID());
        return б != null && б.суд == Суд.МУСОР;
    }

    public boolean ждётСуда(ItemEntity e) {
        Бросок б = this.все.get(e.getUUID());
        return б != null && б.суд == Суд.ЛЕТИТ;
    }

    public Boolean судил(ItemEntity e) {
        Бросок б = this.все.get(e.getUUID());
        if (б == null || б.суд == Суд.ЛЕТИТ) {
            return null;
        }
        return б.взять();
    }

    public ItemEntity ближнийПодарок(BoryaEntity who, Predicate<ItemStack> какой) {
        ItemEntity ближний = null;
        for (Бросок б : this.все.values()) {
            ItemEntity e = б.вещь;
            if (!б.взять() || б.недойти || !e.isAlive() || !какой.test(e.getItem()) || !Pickup.лежит(e) || Pickup.достаёт(who, e) || (double)e.distanceTo((Entity)who) > 8.0 || ближний != null && !(e.distanceToSqr((Entity)who) < ближний.distanceToSqr((Entity)who))) continue;
            ближний = e;
        }
        return ближний;
    }

    public void недойти(ItemEntity e) {
        Бросок б = this.все.get(e.getUUID());
        if (б != null) {
            б.недойти = true;
        }
    }

    public ItemEntity глядеть(long сейчас) {
        Бросок последний = null;
        for (Бросок б : this.все.values()) {
            boolean глядит = б.суд == Суд.ЛЕТИТ || б.суд == Суд.ПРОСЬБА && сейчас - б.бросилВ <= 50L || б.судилВ >= 0L && сейчас - б.судилВ <= 20L;
            if (!глядит || !б.вещь.isAlive() || последний != null && б.бросилВ < последний.бросилВ) continue;
            последний = б;
        }
        return последний != null ? последний.вещь : null;
    }

    public boolean мусорРядом(Player ты, BoryaEntity who) {
        for (Бросок б : this.все.values()) {
            if (б.суд != Суд.МУСОР || б.кто != ты || !б.вещь.isAlive() || !((double)б.вещь.distanceTo((Entity)who) <= 8.0)) continue;
            return true;
        }
        return false;
    }

    public int этоТебе(Player ты, BoryaEntity who) {
        int стало = 0;
        for (Бросок б : this.все.values()) {
            if (б.суд != Суд.МУСОР || б.кто != ты || !б.вещь.isAlive() || !((double)б.вещь.distanceTo((Entity)who) <= 8.0)) continue;
            б.суд = Суд.ПОДАРОК;
            б.недойти = false;
            ++стало;
        }
        McFriend.LOGGER.info("Боря: «Это тебе» — {} мусорных стали подарками", стало);
        return стало;
    }

    public static enum Суд {
        ЛЕТИТ,
        ПОДАРОК,
        МУСОР,
        ПРОСЬБА;

    }

    public static final class Бросок {
        final ItemEntity вещь;
        final Player кто;
        final double угол;
        final double даль;
        final double скорость;
        Суд суд;
        double процент = -1.0;
        double упала = -1.0;
        long судилВ = -1L;
        long бросилВ;
        boolean недойти;

        Бросок(ItemEntity вещь, Player кто, double угол, double даль, double скорость, Суд суд, long бросилВ) {
            this.вещь = вещь;
            this.кто = кто;
            this.угол = угол;
            this.даль = даль;
            this.скорость = скорость;
            this.суд = суд;
            this.бросилВ = бросилВ;
        }

        boolean взять() {
            return this.суд == Суд.ПОДАРОК || this.суд == Суд.ПРОСЬБА;
        }
    }
}

