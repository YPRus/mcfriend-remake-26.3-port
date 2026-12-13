/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

final class Уверенность {
    static final double ЗАПАС = 10.0;
    static final double СЧИТАЕТ = 16.0;
    static final double НА_ТЕБЕ = 5.0;
    static final double НА_ТЕБЕ_НЕ_ИЗ_ТАБЛИЦЫ = 2.0;
    static final double НЕ_ИЗ_ТАБЛИЦЫ = 50.0;
    static final double НИКОГДА = 1000.0;
    private static final float ВЕСЬ_ЗАПАС_ОТ = 0.75f;
    private static final double СЛЕДУЮЩИЙ_ПРИ_РАЗМАХЕ = 0.6666666666666666;
    private static final double КРИПЕР_У_ДОМА = 12.0;
    static final double НЕЙТРАЛЬНЫЙ_ОТ = 5.0;
    static final double УВЕРЕННЫЙ_ОТ = 10.0;

    static double вес(Mob м, boolean незеритВесь) {
        EntityType т = м.getType();
        if (т == net.minecraft.world.entity.EntityTypes.BEE || т == net.minecraft.world.entity.EntityTypes.WARDEN || т == net.minecraft.world.entity.EntityTypes.WITHER || т == net.minecraft.world.entity.EntityTypes.ENDER_DRAGON || т == net.minecraft.world.entity.EntityTypes.ELDER_GUARDIAN || т == net.minecraft.world.entity.EntityTypes.PHANTOM) {
            return 1000.0;
        }
        if (м instanceof Slime) {
            Slime слизень = (Slime)м;
            if (!(м instanceof MagmaCube)) {
                return слизень.getSize() >= 4 ? 8.0 : 2.0;
            }
        }
        if (т == net.minecraft.world.entity.EntityTypes.SILVERFISH || т == net.minecraft.world.entity.EntityTypes.ENDERMITE || т == net.minecraft.world.entity.EntityTypes.GOAT) {
            return 2.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.SPIDER || т == net.minecraft.world.entity.EntityTypes.WOLF) {
            return 4.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.SKELETON || т == net.minecraft.world.entity.EntityTypes.STRAY || т == net.minecraft.world.entity.EntityTypes.BOGGED) {
            // Скелетов Боря не боится до дрожи: без навыка идёт в драку, с навыком
            // уклонения считает их заметно легче. Раньше без навыка он всегда убегал.
            return Снаряжение.навыкСкелетов() ? 6.0 : 8.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.PILLAGER) {
            return Снаряжение.навыкСкелетов() ? 15.0 : 1000.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.DROWNED && (м.getMainHandItem().getItem() == Items.TRIDENT)) {
            return незеритВесь ? 15.0 : 1000.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.CREEPER) {
            return Снаряжение.навыкКрипера() ? 12.0 : 1000.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.ZOMBIE || т == net.minecraft.world.entity.EntityTypes.HUSK || т == net.minecraft.world.entity.EntityTypes.ZOMBIE_VILLAGER || т == net.minecraft.world.entity.EntityTypes.DROWNED) {
            Zombie зомби;
            return м instanceof Zombie && (зомби = (Zombie)м).isBaby() ? 8.0 : 6.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.CAVE_SPIDER) {
            return 8.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.WITCH || т == net.minecraft.world.entity.EntityTypes.POLAR_BEAR || т == net.minecraft.world.entity.EntityTypes.GUARDIAN || т == net.minecraft.world.entity.EntityTypes.ZOMBIFIED_PIGLIN || т == net.minecraft.world.entity.EntityTypes.VEX) {
            return 16.0;
        }
        if (т == net.minecraft.world.entity.EntityTypes.VINDICATOR || т == net.minecraft.world.entity.EntityTypes.ENDERMAN || т == net.minecraft.world.entity.EntityTypes.EVOKER) {
            return 30.0;
        }
        return 50.0;
    }

    static boolean вплотную(Mob м) {
        EntityType т = м.getType();
        return !Enemies.стрелок(м) && т != net.minecraft.world.entity.EntityTypes.WITCH && т != net.minecraft.world.entity.EntityTypes.CREEPER && т != net.minecraft.world.entity.EntityTypes.GUARDIAN && т != net.minecraft.world.entity.EntityTypes.EVOKER && (т != net.minecraft.world.entity.EntityTypes.DROWNED || !(м.getMainHandItem().getItem() == Items.TRIDENT));
    }

    static double запас(BoryaEntity who) {
        return Уверенность.запас(who, false, null);
    }

    static double запас(BoryaEntity who, boolean стрелки, Mob цель) {
        float доля = who.getHealth() / who.getMaxHealth();
        return (10.0 + Снаряжение.бонус(who, стрелки, (Entity)цель)) * (double)(доля > 0.75f ? 1.0f : доля);
    }

    static boolean стрелкиВСчёте(BoryaEntity who, Mob цель) {
        if (цель != null && Enemies.стрелок(цель)) {
            return true;
        }
        Enemies враги = who.враги();
        for (Mob м : враги.злые()) {
            if (!м.isAlive() || !((double)м.distanceTo((Entity)who) <= 16.0) || !враги.знает(м) || !Enemies.стрелок(м)) continue;
            return true;
        }
        return false;
    }

    static double сумма(BoryaEntity who, Mob цель) {
        double сумма = 0.0;
        double самый = цель == null ? 0.0 : Уверенность.сколько(who, цель);
        Enemies враги = who.враги();
        for (Mob м : враги.злые()) {
            if (!м.isAlive() || м == цель || (double)м.distanceTo((Entity)who) > 16.0 || !враги.знает(м)) continue;
            сумма += Уверенность.сколько(who, м);
            самый = Math.max(самый, Уверенность.сколько(who, м));
        }
        сумма = цель == null ? сумма : сумма + Уверенность.сколько(who, цель);
        return Снаряжение.умеетРазмах(who) ? самый + (сумма - самый) * 0.6666666666666666 : сумма;
    }

    private static double сколько(BoryaEntity who, Mob м) {
        double вес = Уверенность.вес(м, Снаряжение.незеритВесь(who));
        return Threat.наКого(м) instanceof Player && Уверенность.вплотную(м) ? вес / (вес == 50.0 ? 2.0 : 5.0) : вес;
    }

    static boolean осилит(BoryaEntity who, Mob цель) {
        return Уверенность.сумма(who, цель) <= Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, цель), цель);
    }

    static Set<String> метки(BoryaEntity who, Mob цель) {
        ServerLevel мир;
        Level Level;
        HashSet<String> метки = new HashSet<String>(Enemies.про(цель));
        Enemies враги = who.враги();
        int ещё = 0;
        boolean разные = false;
        for (Mob м : враги.злые()) {
            if (!м.isAlive() || м == цель || !((double)м.distanceTo((Entity)who) <= 16.0) || !враги.знает(м)) continue;
            ++ещё;
            разные |= м.getType() != цель.getType();
        }
        if (ещё > 0) {
            метки.add("много");
        }
        if (разные) {
            метки.add("разные");
        }
        if (цель instanceof Drowned) {
            метки.add(цель.isInWater() ? "в воде" : "на суше");
        }
        if ((Level = who.level()) instanceof ServerLevel && (мир = (ServerLevel)Level).getPoiManager().sectionsToVillage(net.minecraft.core.SectionPos.of(who.blockPosition())) <= 1) {
            метки.add("в деревне");
        }
        HomeMemory.Дом дом = who.дом().дом();
        if (цель instanceof Creeper && дом != null && Math.hypot(цель.getX() - дом.x(), цель.getZ() - дом.z()) <= 12.0) {
            метки.add("у дома");
        }
        метки.add(Уверенность.тон(Уверенность.сильнее(who, цель)));
        if (who.getMainHandItem().isEmpty()) {
            метки.add("кулаки");
        }
        return метки;
    }

    static double сильнее(BoryaEntity who, Mob цель) {
        return Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, цель), цель) - Уверенность.сумма(who, цель);
    }

    static String тон(double сильнее) {
        return сильнее >= 10.0 ? "уверенный" : (сильнее >= 5.0 ? "нейтральный" : "неуверенный");
    }

    static String тонДоДраки(BoryaEntity who, Mob цель) {
        boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.entityTags().contains("mcfriend.без_драки");
        return дерётся ? Уверенность.тон(Уверенность.сильнее(who, цель)) : "неуверенный";
    }

    private Уверенность() {
    }
}

