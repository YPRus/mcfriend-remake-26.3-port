/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ActionLog;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.task.Уверенность;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;

public final class Fight
implements Task {
    static final int RANK = 56;
    public static boolean всегда;
    public static final String БЕЗ_ДРАКИ = "mcfriend.без_драки";
    static final float КУЛАК = 2.0f;
    static final double ДОСТАТЬ = 2.6;
    static final int УДАР_КАЖДЫЕ = 12;
    static final int ОТХОД = 8;
    static final double НА_БОРЮ = 16.0;
    public static final double НА_ТЕБЯ = 32.0;
    static final double ДЕРЖИТ = 40.0;
    static final int НЕ_ДОСТАЛ = 200;
    static final int ПОСЛЕ_БРОСИЛ = 100;
    static final int ДЕРЖИТ_БЕЗ_ЦЕЛИ = 30;
    static final int СМЕНА_ЦЕЛИ = 20;
    private static final double ЛУК_БЛИЖЕ = 5.0;
    private static final double ЛУК_ДАЛЬШЕ = 16.0;
    private static final int ЛУК_НАТЯГ = 20;
    private static final int ЛУК_ПАУЗА = 10;
    private static final float ЛУК_РАЗБРОС = 2.0f;
    private static final float ЛУК_УРОН = 3.0f;
    private static final int ВБОК_С_ТИКА = 12;
    private static final int ВБОК_С_ТИКА_НА_СТУПЕНЬКУ = 4;
    private static final int ВБОК_ПОСЛЕ = 5;
    private static final double ВБОК_ПРЯМО = 5.0;
    private static final double ВБОК_ЗА_ТИК = 0.28;
    private static final double ХОД_ЗА_ТИК = 2.158;
    private static final double ЛУК_ВПЕРЁД = 0.5;
    private static final double ЛУК_НИЖЕ_ГЛАЗ = 0.2;
    private static final double ОТСКОК = 8.0;
    private static final int ОТСКОК_ТИКОВ = 30;
    private static final double КРИПЕР_ОПАСНО = 6.0;
    private static final double БЕГОМ_ЗА_ТИК = 0.28;
    private static final int РАЗБЕГ = 3;
    private static final int ЯМА_СМОТРИТ = 6;
    private static final int ЯМА_ВЫШЕ = 2;
    private static final double КРИПЕР_ОТБРОС = 0.5;
    private long отскокДо;
    private static final double ЩИТ_ВБЛИЗИ = 4.0;
    private static final int НЕ_К_ТЕБЕ_ПОСЛЕ = 40;
    static final int ЗАДЕВАЕТ_ОТ = 60;
    static final int ЗАДЕВАЕТ_РАЗБРОС = 40;
    static final int ФРАЗА_НЕ_ЧАЩЕ = 300;
    static final int ФРАЗА_ЧЕРЕЗ = 10;
    static final int ПЕРЕКЛЮЧЕНИЕ = 100;
    static final int ПЕРЕКЛЮЧЕНИЕ_ЗА_СПИНОЙ = 20;
    private static final Map<UUID, BoryaEntity> БОРЯ_БИЛ;
    private static final Map<UUID, Float> ТВОЙ_УРОН;
    private final Map<UUID, Float> мойУрон = new HashMap<UUID, Float>();
    private final Set<UUID> битые = new HashSet<UUID>();
    private final Set<String> группыБитых = new HashSet<String>();
    private UUID отскокСказанПро;
    private UUID щитСказанПро;
    private boolean криперРванул;
    private static final Map<UUID, Long> КРИПЕР_ДРАКИ;
    private final Map<UUID, AbstractArrow> летятВБорю = new HashMap<UUID, AbstractArrow>();
    public static final int ИЗРЕДКА = 3;
    private Mob цель;
    private boolean бил;
    private boolean кончилось;
    private long сбилиВ = -1L;
    private long натягиваетС;
    private long готовВ;
    private long послалВ = -4611686018427387904L;
    private BlockPos куда;
    private BlockPos отскокКуда;
    private long отскокВ = -4611686018427387904L;
    private long вбокДо = -4611686018427387904L;
    private int вбокСторона = 1;
    private int отходит;
    private long доставалС = -1L;
    private long неБратьсяДо = -4611686018427387904L;
    private long фразаВ = -4611686018427387904L;
    private long фразаДракиВ = -1L;
    private double труднее = Double.MAX_VALUE;
    private boolean изЗаСпины;
    private long бежитЗаСпинуС = -1L;
    private long безЦелиС = -1L;
    private long задетьВ = -1L;
    private LivingEntity наКого;
    private long переключилВ = -4611686018427387904L;
    private long сменилЦельВ = -4611686018427387904L;
    private int ударов;
    private boolean доСмерти;
    static final double ОТБИВАЕТСЯ_БЛИЖЕ = 8.0;
    private static final double МИМО_РЯДОМ = 2.5;
    private static final double ТОЛПА_СЧИТАЕТ = 8.0;
    private static final double ТОЛПА_ДЕРЖИТ = 2.0;
    private static final double ТОЛПА_ДВИЖЕТСЯ = 0.02;
    private static final int ТОЛПА_ЖДЁТ = 60;
    private long толпаЖдётС = -1L;
    private static final double СПЕРЕДИ_УГОЛ = 70.0;
    private static final double СПЕРЕДИ_СЧИТАЕТ = 10.0;
    private static final double СПЕРЕДИ_ЗА_ЩИТОМ = 2.5;
    private static final int СПЕРЕДИ_ТИКОВ = 60;
    private long спередиС = -1L;
    private long спередиНеДо = -4611686018427387904L;
    private static final double ДОСТАТЬ_СВЕРХУ = 3.0;
    private static final double ПРЫЖОК_ЗАПАС = 0.15;
    private static final int ПРОМАХ_БЕЗ_ПРЫЖКА = 20;
    private static final float В_ПРЫЖКЕ = 1.5f;
    private static final int ПРЫЖОК_ТИКОВ = 16;
    private static final int ПРЫЖОК_ДО_СПУСКА = 6;
    private static final int ПРЫЖОК_ДО_ЗЕМЛИ = 12;
    private long прыгнулВ = -1L;
    private long безПрыжкаДо = -4611686018427387904L;
    private BlockPos прыгнулНа = BlockPos.ZERO;
    static final int ОПЫТ_ГОЛЕМ = 5;

    private void побил(Mob м) {
        this.битые.add(м.getUUID());
        this.группыБитых.add(Enemies.группа(м));
    }

    private void забытьБитых() {
        this.битые.clear();
        this.группыБитых.clear();
    }

    public static boolean ждалВзрыва(Entity кто, long когда) {
        Long был = кто == null ? null : КРИПЕР_ДРАКИ.get(кто.getUUID());
        return был != null && когда - был <= 100L;
    }

    boolean доСмерти() {
        return this.доСмерти;
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((кто, откуда, база, сколько, блок) -> {
            if (кто instanceof Mob && откуда.getEntity() instanceof Player) {
                if (ТВОЙ_УРОН.size() > 256) {
                    ТВОЙ_УРОН.clear();
                }
                ТВОЙ_УРОН.merge(кто.getUUID(), Float.valueOf(сколько), Float::sum);
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((кто, откуда) -> {
            if (кто instanceof Mob) {
                Mob м = (Mob)кто;
                BoryaEntity боря = БОРЯ_БИЛ.remove(м.getUUID());
                ТВОЙ_УРОН.remove(м.getUUID());
                if (боря != null && боря.isAlive()) {
                    Fight.опыт(боря, м);
                }
            }
        });
    }

    private static void опыт(BoryaEntity who, Mob м) {
        Object object;
        int вес = м instanceof IronGolem ? 5 : (int)Math.min(Уверенность.вес(м, Снаряжение.незеритВесь(who)), 50.0);
        int уровень = FightProgress.добавитьОпыт(вес);
        McFriend.LOGGER.info("Боря: опыт боя +{} за {}, теперь {}/{}, уровень {}", new Object[]{вес, м.getName().getString(), FightProgress.опыт(), FightProgress.нужноОпыта(), FightProgress.уровень()});
        if (уровень > 0 && (object = who.level()) instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)object;
            мир.sendParticles((ParticleOptions)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
            who.показалУровень();
            for (Player игрок : мир.players()) {
                if (!((double)игрок.distanceTo((Entity)who) <= 32.0)) continue;
                игрок.sendOverlayMessage((Component)Component.translatable((String)"mcfriend.fight.level", (Object[])new Object[]{уровень}));
                net.donila.friend.data.PlayerSound.play(игрок, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.0f);
                net.donila.friend.data.PlayerSound.play(игрок, (SoundEvent)SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.8f, 1.0f);
                игрок.sendSystemMessage((Component)Component.translatable((String)"mcfriend.fight.level_chat", (Object[])new Object[]{уровень, Component.keybind((String)"key.mcfriend.skills")}).withStyle(ChatFormatting.GREEN));
            }
        }
    }

    @Override
    public String name() {
        return "дерётся";
    }

    @Override
    public int rank() {
        return 56;
    }

    @Override
    public String doing() {
        return this.цель == null ? "" : this.цель.getName().getString();
    }

    private static boolean наНегоВПути(BoryaEntity who) {
        Mob м = who.враги().нацелился(who);
        if (м != null && ((double)м.distanceTo((Entity)who) <= 8.0 || who.hurtTime > 0)) {
            return true;
        }
        return who.hurtTime > 0 && who.getLastHurtByMob() instanceof Enemy;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        boolean берётся;
        Foe foe;
        if (this.изЗаСпины && !(who.tasks().current() instanceof Fight) && Fight.злыхНет(who)) {
            this.изЗаСпины = false;
            this.бежитЗаСпинуС = -1L;
            this.труднее = Double.MAX_VALUE;
            this.забытьБитых();
        }
        if (!this.изЗаСпины && Foe.бежитКТебе(who)) {
            this.изЗаСпины = true;
            this.бежитЗаСпинуС = who.level().getGameTime();
        }
        this.считатьЗаСпиной(who);
        boolean загнан = Foe.загнан(who);
        if (!всегда && !OpenSkills.бой() || who.entityTags().contains(БЕЗ_ДРАКИ) || !who.isAlive() || who.погиб() || who.isSleeping() || who.ordered() || !загнан && (Tiredness.устал(who) || who.level().getGameTime() < this.неБратьсяДо || who.вПутиДомой() && !Fight.наНегоВПути(who)) || !who.нораОткрыть().isEmpty()) {
            return false;
        }
        Task task = who.tasks().current();
        if (task instanceof Foe && (foe = (Foe)task).укрылся()) {
            return false;
        }
        Mob м = this.кого(who);
        if (м != null && загнан) {
            McFriend.LOGGER.info("Боря: ни убежать, ни зарыться — дерусь до конца");
            this.доСмерти = true;
            return true;
        }
        boolean bl = берётся = м != null && Foe.можноВДраку(who, м) && Уверенность.осилит(who, м) && !Fight.раненНаТебе(who, м);
        if (!берётся && м != null && this.цель != null && who.level().getGameTime() - this.сбилиВ <= 1L) {
            this.бросил(who, this.цель, true);
        }
        return берётся;
    }

    private void считатьЗаСпиной(BoryaEntity who) {
        if (this.бежитЗаСпинуС < 0L) {
            return;
        }
        long сейчас = who.level().getGameTime();
        if (Foe.заСпиной(who)) {
            this.бежитЗаСпинуС = -1L;
            this.неБратьсяДо = сейчас + 100L;
        } else if (Foe.бежитКТебе(who)) {
            this.неБратьсяДо = сейчас + 100L;
        } else if (сейчас - this.бежитЗаСпинуС > 40L) {
            this.бежитЗаСпинуС = -1L;
        }
    }

    static boolean возьмётся(BoryaEntity who, Mob м) {
        return (всегда || OpenSkills.бой()) && !who.entityTags().contains(БЕЗ_ДРАКИ) && who.isAlive() && !who.погиб() && !who.isSleeping() && !who.ordered() && !Tiredness.устал(who) && who.нораОткрыть().isEmpty() && Уверенность.осилит(who, м) && !Fight.раненНаТебе(who, м) && !who.вПутиДомой();
    }

    private static boolean раненНаТебе(BoryaEntity who, Mob м) {
        return who.ранен() && Threat.наКого(м) instanceof Player && Уверенность.вплотную(м);
    }

    private Mob кого(BoryaEntity who) {
        Mob бьёшь;
        Mob ударил;
        Mob наБорю;
        Mob ближе;
        Enemies враги = who.враги();
        if (this.цель != null && this.цель.isAlive() && this.цель.level() == who.level() && (double)this.цель.distanceTo((Entity)who) <= 40.0) {
            long сейчас = who.level().getGameTime();
            ближе = this.ближеЦели(who, враги, сейчас);
            if (ближе != null) {
                return ближе;
            }
            if (this.бил || Threat.наКого(this.цель) != null) {
                this.безЦелиС = -1L;
                return this.цель;
            }
            if (this.безЦелиС < 0L) {
                this.безЦелиС = сейчас;
            }
            if (сейчас - this.безЦелиС <= 30L) {
                return this.цель;
            }
        }
        if ((наБорю = враги.нацелился(who)) != null && (double)наБорю.distanceTo((Entity)who) <= 16.0 && (this.бил || враги.видит(наБорю) || (double)наБорю.distanceTo((Entity)who) < 4.0)) {
            return наБорю;
        }
        LivingEntity напал = who.getLastHurtByMob();
        if (who.вПутиДомой() && who.hurtTime > 0 && напал instanceof Mob && Enemies.злой(ударил = (Mob)напал) && (double)ударил.distanceTo((Entity)who) <= 16.0) {
            return ударил;
        }
        Player ты = who.level().getNearestPlayer((Entity)who, 32.0);
        if (ты == null || ты.isSpectator()) {
            return null;
        }
        Mob наТебя = враги.наТебя(ты);
        if (наТебя != null && (this.бил || враги.видит(наТебя))) {
            return наТебя;
        }
        LivingEntity livingEntity = ты.getLastHurtMob();
        return livingEntity instanceof Mob && (бьёшь = (Mob)livingEntity).isAlive() && Enemies.злой(бьёшь) && враги.видит(бьёшь) && ты.tickCount - ты.getLastHurtMobTimestamp() <= 60 ? бьёшь : null;
    }

    private Mob ближеЦели(BoryaEntity who, Enemies враги, long сейчас) {
        if (сейчас - this.сменилЦельВ < 20L) {
            return null;
        }
        Mob наБорю = враги.нацелился(who);
        if (наБорю == null || наБорю == this.цель || (double)наБорю.distanceTo((Entity)who) > 16.0 || !this.бил && !враги.видит(наБорю) && !((double)наБорю.distanceTo((Entity)who) < 4.0)) {
            return null;
        }
        return наБорю.distanceTo((Entity)who) < this.цель.distanceTo((Entity)who) ? наБорю : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        boolean свежая;
        this.кончилось = false;
        this.отходит = 0;
        this.куда = null;
        this.доставалС = -1L;
        boolean bl = свежая = !this.бил && !this.изЗаСпины;
        if (свежая) {
            this.труднее = Double.MAX_VALUE;
            this.забытьБитых();
        }
        who.дерётся(true);
        who.безЛопаты(true);
        Mob м = this.кого(who);
        if (м == null) {
            this.кончилось = true;
            return;
        }
        if (свежая) {
            who.снаряжение().достатьМеч(who, (Entity)м);
        } else {
            who.снаряжение().вернутьМеч(who, (Entity)м);
        }
        long сейчас = who.level().getGameTime();
        if (м != this.цель) {
            this.сНовым(who, м);
        }
        if (!this.изЗаСпины && сейчас - this.фразаВ >= 300L) {
            this.фразаДракиВ = сейчас + 10L;
        }
    }

    private void передДракой(BoryaEntity who, Mob м, long сейчас) {
        if (this.фразаДракиВ < 0L || сейчас < this.фразаДракиВ) {
            return;
        }
        this.фразаДракиВ = -1L;
        if (this.бил) {
            return;
        }
        this.фразаВ = сейчас;
        boolean наТебе = Threat.наКого(м) instanceof Player;
        McFriend.LOGGER.info("Боря: дерусь — {} в {} бл, {}, сумма {} из {}", new Object[]{м.getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(м.distanceTo((Entity)who))), наТебе ? "на тебе, помогаю" : "на мне", String.format(Locale.ROOT, "%.1f", Уверенность.сумма(who, м)), String.format(Locale.ROOT, "%.1f", Уверенность.запас(who))});
        if (наТебе) {
            this.помочь(who, м);
        } else {
            Remark.сказать(who, Lines.БОЙ_ДЕРУСЬ, this, Уверенность.метки(who, м));
        }
    }

    private void помочь(BoryaEntity who, Mob м) {
        Set<String> метки = Уверенность.метки(who, м);
        ArrayList<String> точнее = new ArrayList<String>();
        if (метки.contains("много")) {
            точнее.add("много");
        }
        for (String string : Enemies.ПРИМЕТЫ) {
            if (!метки.contains(string)) continue;
            точнее.add(string);
        }
        String группа = Enemies.группа(м);
        if (!группа.isEmpty()) {
            точнее.add(группа);
        }
        for (String string : точнее) {
            if (!Lines.сМеткой(Lines.БОЙ_ПОМОГАЮ, string)) continue;
            Remark.сказать(who, Lines.БОЙ_ПОМОГАЮ, this, метки, Set.of(string));
            return;
        }
        HashSet<String> hashSet = new HashSet<String>(метки);
        hashSet.removeAll(Enemies.ГРУППЫ);
        hashSet.removeAll(Enemies.ПРИМЕТЫ);
        hashSet.remove("много");
        Remark.сказать(who, Lines.БОЙ_ПОМОГАЮ, this, hashSet);
    }

    static float силаОхоты(BoryaEntity who, Mob м) {
        double сумма = Уверенность.сумма(who, м);
        if (сумма <= 0.0) {
            return 1.0f;
        }
        return (float)Mth.clamp((double)(Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, м), м) / сумма - 1.0), (double)0.0, (double)1.0);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean бьёт(BoryaEntity who, Mob м) {
        Task task = who.tasks().current();
        if (!(task instanceof Fight)) return false;
        Fight драка = (Fight)task;
        if (драка.цель != м) return false;
        return true;
    }

    private void сНовым(BoryaEntity who, Mob м) {
        this.цель = м;
        this.сменилЦельВ = who.level().getGameTime();
        who.eyes().стеречь((Entity)м);
        this.безЦелиС = -1L;
        this.наКого = Threat.наКого(м);
        this.переключилВ = -4611686018427387904L;
        who.враги().заметил(м);
    }

    @Override
    public void tick(BoryaEntity who) {
        Creeper крипер;
        double даль;
        if (this.кончилось) {
            return;
        }
        long тик = who.level().getGameTime();
        Mob Mob = this.цель;
        if (Mob instanceof Creeper) {
            Creeper крипер2 = (Creeper)Mob;
            if (!крипер2.isAlive() && крипер2.getHealth() > 0.0f && !this.криперРванул) {
                this.рванул(who, крипер2, тик);
            } else if (крипер2.isAlive()) {
                КРИПЕР_ДРАКИ.put(крипер2.getUUID(), тик);
            }
        }
        if (тик % 200L == 0L) {
            КРИПЕР_ДРАКИ.values().removeIf(когда -> тик - когда > 200L);
        }
        this.мимо(who);
        Mob м = this.кого(who);
        if (м == null) {
            this.победил(who);
            return;
        }
        if (!this.доСмерти && (!Уверенность.осилит(who, м) || Tiredness.устал(who) || Fight.раненНаТебе(who, м))) {
            this.бросил(who, м, false);
            return;
        }
        if (м != this.цель) {
            this.сНовым(who, м);
        }
        long сейчас = who.level().getGameTime();
        if (this.прыгнулВ >= 0L && who.onGround() && сейчас - this.прыгнулВ > 2L) {
            this.прыгнулВ = -1L;
            this.безПрыжкаДо = сейчас + 20L;
        }
        who.охотаСила(Fight.силаОхоты(who, м));
        who.eyes().бой(17);
        this.передДракой(who, м, сейчас);
        this.труднее = Math.min(this.труднее, Уверенность.сильнее(who, м));
        who.снаряжение().дерётся(who);
        this.вражда(who, м, сейчас);
        who.eyes().смотреть((Entity)м);
        who.враги().стеречь(м);
        Lines.Фраза фраза = who.bubble().фразаСейчас();
        if (фраза != null && фраза.пятится() && who.bubble().моя(this) && м instanceof Creeper && Enemies.шипит(м) && (double)who.distanceTo((Entity)м) < 6.0) {
            McFriend.LOGGER.info("Боря: крипер зашипел — «{}» обрываю", фраза.текст());
            who.bubble().замолчать();
            фраза = null;
        }
        if (фраза != null && фраза.пятится() && who.bubble().моя(this)) {
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                who.stop();
            }
            Fear.шагНазад(who, (Entity)м);
            return;
        }
        double d = даль = this.прыгнулВ >= 0L && !who.onGround() ? Fight.поЗемле((LivingEntity)who, (LivingEntity)м) : (double)who.distanceTo((Entity)м);
        if (this.луком(who, м, даль, сейчас)) {
            return;
        }
        if (м instanceof Creeper && this.сКрипером(who, крипер = (Creeper)м, даль, сейчас)) {
            return;
        }
        if (this.уклоняется(who, м, сейчас)) {
            return;
        }
        if (this.держатьСпереди(who, м, сейчас)) {
            return;
        }
        if (this.вТолпе(who, м, даль, сейчас)) {
            return;
        }
        double d2 = this.прыгнулВ >= 0L && !who.onGround() ? 3.0 : 2.6;
        if (даль > d2 || !who.hasLineOfSight((Entity)м)) {
            if (this.прыгнулВ < 0L && !(м instanceof Creeper) && сейчас >= this.готовВ - 6L && who.hasLineOfSight((Entity)м) && this.прыгнуть(who, м, сейчас)) {
                return;
            }
            this.подойти(who, м, сейчас);
            return;
        }
        this.доставалС = -1L;
        if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
            who.stop();
        }
        this.куда = null;
        if (this.задел(who, м, сейчас)) {
            return;
        }
        if (Fight.арбалет(м) && (Fight.целится(м) || Fight.летит(who, м)) && Fight.наБорю(who, м) && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
            return;
        }
        if (this.прыгнулВ >= 0L && this.вПрыжке(who, м, сейчас)) {
            return;
        }
        if (сейчас >= this.готовВ - 6L && this.прыгнуть(who, м, сейчас)) {
            return;
        }
        if (сейчас >= this.готовВ) {
            who.опуститьЩит();
            this.ударить(who, м, сейчас, Fight.падает(who));
            return;
        }
        if (Снаряжение.умеетЩит(who) && Fight.наБорю(who, м) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
        } else {
            who.опуститьЩит();
        }
        if (this.отходит > 0) {
            --this.отходит;
            Fear.шагНазад(who, (Entity)м);
        }
    }

    private boolean луком(BoryaEntity who, Mob м, double даль, long сейчас) {
        boolean рванёт;
        boolean bl = рванёт = м instanceof Creeper && Enemies.шипит(м) && даль < 6.0;
        if (даль < 5.0 || даль > 16.0 || рванёт || !Снаряжение.умеетЛук(who) || !who.hasLineOfSight((Entity)м) || Fight.наЛинии(who, м)) {
            if (who.isUsingItem() && ((who.getUseItem().getItem() == Items.BOW) || (who.getUseItem().getItem() == Items.CROSSBOW))) {
                who.stopUsingItem();
            }
            who.снаряжение().убратьЛук(who, (Entity)м);
            return false;
        }
        who.снаряжение().достатьЛук(who);
        if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
            who.stop();
        }
        this.куда = null;
        this.доставалС = -1L;
        if ((Fight.целится(м) || Fight.летит(who, м)) && Fight.наБорю(who, м) && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
            return true;
        }
        who.опуститьЩит();
        if (!who.isUsingItem()) {
            if (сейчас >= this.готовВ && !who.снаряжение().лукТолькоВзял(who)) {
                who.startUsingItem(InteractionHand.MAIN_HAND);
                this.натягиваетС = сейчас;
            }
        } else if (сейчас - this.натягиваетС >= 20L) {
            this.выстрел(who, м, сейчас);
        }
        return true;
    }

    private boolean сКрипером(BoryaEntity who, Creeper крипер, double даль, long сейчас) {
        if (даль <= 2.6 && сейчас >= this.готовВ && сейчас >= this.отскокДо && who.hasLineOfSight((Entity)крипер)) {
            who.опуститьЩит();
            return false;
        }
        if (Enemies.шипит((Mob)крипер) && даль < 6.0) {
            if (!Fight.успеет(who, крипер) && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
                if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                    who.stop();
                }
                Fear.телом(who, (Entity)крипер);
                who.поднятьЩит();
                if (!крипер.getUUID().equals(this.щитСказанПро)) {
                    this.щитСказанПро = крипер.getUUID();
                    Remark.сказать(who, Lines.БОЙ_КРИПЕР_ЩИТ, this);
                }
                return true;
            }
            who.опуститьЩит();
            this.отскочить(who, (Mob)крипер, сейчас);
            this.отскокСказать(who, крипер);
            return true;
        }
        if (сейчас < this.отскокДо) {
            who.опуститьЩит();
            this.отскочить(who, (Mob)крипер, сейчас);
            if (Enemies.шипит((Mob)крипер)) {
                this.отскокСказать(who, крипер);
            }
            return true;
        }
        return false;
    }

    private void отскокСказать(BoryaEntity who, Creeper крипер) {
        if (!крипер.getUUID().equals(this.отскокСказанПро)) {
            this.отскокСказанПро = крипер.getUUID();
            Remark.сказать(who, Lines.БОЙ_КРИПЕР_ОТСКОК, this);
        }
    }

    private void рванул(BoryaEntity who, Creeper крипер, long сейчас) {
        this.криперРванул = true;
        boolean задело = сейчас - who.взрывомВ() <= 5L;
        McFriend.LOGGER.info("Боря: крипер рванул, {}", (задело ? "задело" : "цел"));
        Remark.сказать(who, задело ? Lines.БОЙ_КРИПЕР_ЗАДЕЛО : Lines.БОЙ_КРИПЕР_ЦЕЛ, this);
    }

    public static void рванулЗадело(BoryaEntity who) {
        McFriend.LOGGER.info("Боря: крипер рванул, задело");
        Remark.сказать(who, Lines.БОЙ_КРИПЕР_ЗАДЕЛО, null);
    }

    private void мимо(BoryaEntity who) {
        Vec3 скорость;
        Vec3 грудь = who.position().add(0.0, (double)who.getBbHeight() * 0.5, 0.0);
        for (AbstractArrow стрела : who.level().getEntitiesOfClass(AbstractArrow.class, who.getBoundingBox().inflate(24.0), с -> {
            Mob м;
            Entity patt0$temp;
            return с.isAlive() && (patt0$temp = с.getOwner()) instanceof Mob && Enemies.злой(м = (Mob)patt0$temp);
        })) {
            скорость = стрела.getDeltaMovement();
            if (!(скорость.lengthSqr() > 0.25) || !(скорость.dot(грудь.subtract(стрела.position())) > 0.0)) continue;
            this.летятВБорю.putIfAbsent(стрела.getUUID(), стрела);
        }
        Iterator<AbstractArrow> и = this.летятВБорю.values().iterator();
        while (и.hasNext()) {
            boolean летит;
            AbstractArrow стрела;
            стрела = и.next();
            скорость = стрела.getDeltaMovement();
            boolean bl = летит = стрела.isAlive() && скорость.lengthSqr() > 0.25 && скорость.dot(грудь.subtract(стрела.position())) > 0.0;
            if (летит) continue;
            и.remove();
            if (!стрела.isAlive() || !(стрела.position().distanceTo(грудь) <= 2.5) || who.стрелаПопала(стрела.getUUID()) || who.getRandom().nextInt(3) != 0) continue;
            McFriend.LOGGER.info("Боря: стрела мимо");
            Remark.сказать(who, Lines.БОЙ_МИМО, this);
        }
    }

    private void отскочить(BoryaEntity who, Mob от, long сейчас) {
        boolean бежитТуда;
        BlockPos цель = who.цельХода();
        boolean bl = бежитТуда = this.отскокКуда != null && this.отскокКуда.equals(цель) && (who.ищетДорогу() || !who.getRoute().isEmpty());
        if (бежитТуда && цель.distSqr((Vec3i)от.blockPosition()) > who.blockPosition().distSqr((Vec3i)от.blockPosition())) {
            return;
        }
        if (this.отскокКуда != null && сейчас - this.отскокВ < 10L) {
            return;
        }
        this.куда = Foe.прочьОт(who, от, 8.0, 0);
        if (this.куда == null) {
            double прочьX = who.getX() - от.getX();
            double прочьZ = who.getZ() - от.getZ();
            double даль = Math.max(0.01, Math.hypot(прочьX, прочьZ));
            int x = Mth.floor((double)(who.getX() + прочьX / даль * 8.0));
            int z = Mth.floor((double)(who.getZ() + прочьZ / даль * 8.0));
            this.куда = new BlockPos(x, who.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        }
        this.послалВ = сейчас;
        this.отскокВ = сейчас;
        who.hurry(true);
        who.WalkTo(this.куда);
        this.отскокКуда = who.цельХода();
        ActionLog.отскок(who, (Entity)от, this.куда);
    }

    private static boolean целится(Mob м) {
        if (!Enemies.стрелок(м)) {
            return false;
        }
        if (Fight.арбалет(м)) {
            return Fight.заряжен(м);
        }
        return м.isUsingItem() && м.getTicksUsingItem() >= 6;
    }

    static boolean арбалет(Mob м) {
        return м.getMainHandItem().getItem() instanceof CrossbowItem || м.getOffhandItem().getItem() instanceof CrossbowItem;
    }

    static boolean заряжен(Mob м) {
        return CrossbowItem.isCharged((ItemStack)м.getMainHandItem()) || CrossbowItem.isCharged((ItemStack)м.getOffhandItem());
    }

    private static boolean наБорю(BoryaEntity who, Mob м) {
        return Threat.наКого(м) == who;
    }

    private static boolean летит(BoryaEntity who, Mob стрелок) {
        Vec3 грудь = who.position().add(0.0, (double)who.getBbHeight() * 0.5, 0.0);
        for (AbstractArrow стрела : who.level().getEntitiesOfClass(AbstractArrow.class, who.getBoundingBox().inflate(24.0), с -> с.isAlive() && с.getOwner() == стрелок)) {
            Vec3 скорость = стрела.getDeltaMovement();
            if (!(скорость.lengthSqr() > 0.25) || !(скорость.dot(грудь.subtract(стрела.position())) > 0.0)) continue;
            return true;
        }
        return false;
    }

    static boolean успеет(BoryaEntity who, Creeper крипер) {
        return Fight.успеет(who, крипер, 0);
    }

    private static boolean успеет(BoryaEntity who, Creeper крипер, int позже) {
        if (Fight.вЯме(who, (Mob)крипер)) {
            return false;
        }
        double надо = 6.0 - (double)who.distanceTo((Entity)крипер);
        if (надо <= 0.0) {
            return true;
        }
        double осталось = 30.0 - (double)крипер.getSwelling(1.0f) * 28.0;
        return (double)(позже + 3) + надо / 0.28 < осталось;
    }

    static boolean вЯме(BoryaEntity who, Mob от) {
        double dx = who.getX() - от.getX();
        double dz = who.getZ() - от.getZ();
        double даль = Math.max(0.01, Math.hypot(dx, dz));
        int ноги = who.getBlockY();
        for (int шаг = 1; шаг <= 6; ++шаг) {
            int x = Mth.floor((double)(who.getX() + dx / даль * (double)шаг));
            int z = Mth.floor((double)(who.getZ() + dz / даль * (double)шаг));
            BlockPos земля = Spots.ground((BlockGetter)who.level(), x, z, ноги, 3, 4, who.getBbHeight());
            if (земля != null && земля.getY() - ноги < 2) continue;
            return true;
        }
        return false;
    }

    private boolean уклоняется(BoryaEntity who, Mob м, long сейчас) {
        boolean арбалетЗаряжен;
        if (!Enemies.стрелок(м) || Снаряжение.умеетЩит(who) || !Fight.наБорю(who, м)) {
            return false;
        }
        double кX = м.getX() - who.getX();
        double кZ = м.getZ() - who.getZ();
        double даль = Math.max(0.01, Math.hypot(кX, кZ));
        float лицом = (float)(Mth.atan2((double)кZ, (double)кX) * 57.2957763671875) - 90.0f;
        float вперёд = (float)Mth.clamp((double)((даль - 5.0) / 4.0), (double)-0.5, (double)1.0);
        boolean bl = арбалетЗаряжен = Fight.арбалет(м) && Fight.заряжен(м);
        if (арбалетЗаряжен || м.isUsingItem() && (м.getUseItem().getItem() == Items.BOW) && м.getTicksUsingItem() >= 4) {
            boolean начат;
            boolean bl2 = начат = сейчас <= this.вбокДо;
            if (!начат) {
                Бок бок;
                int сторона = -this.вбокСторона;
                Бок туда = Fight.боком(who, лицом, вперёд, сторона);
                Бок обратно = Fight.боком(who, лицом, вперёд, -сторона);
                if (туда == Бок.НЕЛЬЗЯ || туда == Бок.СТУПЕНЬКА && обратно == Бок.РОВНО) {
                    сторона = -сторона;
                }
                if ((бок = Fight.боком(who, лицом, вперёд, сторона)) == Бок.СТУПЕНЬКА || арбалетЗаряжен || м.getTicksUsingItem() >= 12) {
                    начат = true;
                    this.вбокСторона = сторона;
                    ActionLog.вбок(who, (Entity)м, м.getTicksUsingItem(), (String)(бок == Бок.НЕЛЬЗЯ ? "некуда: по бокам стена, яма или вода" : (сторона > 0 ? "боком влево" : "боком вправо") + (бок == Бок.СТУПЕНЬКА ? ", на ступеньку" : "")));
                }
            }
            if (начат) {
                this.вбокДо = сейчас + 5L;
            }
        }
        if (сейчас > this.вбокДо) {
            return false;
        }
        if (Fight.боком(who, лицом, вперёд, this.вбокСторона) == Бок.НЕЛЬЗЯ) {
            if (Fight.боком(who, лицом, вперёд, -this.вбокСторона) == Бок.НЕЛЬЗЯ) {
                return false;
            }
            this.вбокСторона = -this.вбокСторона;
        }
        if (who.onGround() && Fight.ступенькаВпереди(who, лицом, вперёд, this.вбокСторона)) {
            who.setSprinting(false);
            who.getJumpControl().jump();
        }
        if (who.цельХода() != null || who.ищетДорогу()) {
            who.stop();
        }
        this.куда = null;
        who.setYRot(лицом);
        who.setYBodyRot(лицом);
        who.ходом(вперёд, this.вбокСторона, 0.28 / (2.158 * who.getAttributeValue(Attributes.MOVEMENT_SPEED)));
        who.опуститьЩит();
        if (даль <= 2.6 && сейчас >= this.готовВ && who.hasLineOfSight((Entity)м)) {
            this.ударить(who, м, сейчас, Fight.падает(who));
        }
        return true;
    }

    private boolean держатьСпереди(BoryaEntity who, Mob м, long сейчас) {
        double uz;
        if (!Снаряжение.умеетЩит(who) || сейчас < this.спередиНеДо) {
            return false;
        }
        ArrayList<Mob> злые = new ArrayList<Mob>();
        Mob ближний = null;
        for (Mob з : who.враги().злые()) {
            if (Enemies.стрелок(з) && Fight.арбалет(з)) continue;
            double даль = з.distanceTo((Entity)who);
            if (!з.isAlive() || !(даль <= 10.0) || !Fight.наБорю(who, з) && !(даль <= 4.0)) continue;
            злые.add(з);
            ближний = ближний == null || даль < (double)ближний.distanceTo((Entity)who) ? з : ближний;
        }
        if (злые.size() < 2) {
            this.спередиС = -1L;
            return false;
        }
        double гx = м.getX() - who.getX();
        double гz = м.getZ() - who.getZ();
        double гд = Math.max(0.01, Math.hypot(гx, гz));
        double порог = Math.cos(Math.toRadians(70.0));
        boolean всеСпереди = true;
        for (Mob з : злые) {
            double д;
            double z;
            double x = з.getX() - who.getX();
            всеСпереди &= (x * гx + (z = з.getZ() - who.getZ()) * гz) / ((д = Math.max(0.01, Math.hypot(x, z))) * гд) >= порог;
        }
        if (всеСпереди) {
            this.спередиС = -1L;
            return false;
        }
        if (this.спередиС < 0L) {
            this.спередиС = сейчас;
        } else if (сейчас - this.спередиС > 60L) {
            this.спередиС = -1L;
            this.спередиНеДо = сейчас + 60L;
            return false;
        }
        double cx = 0.0;
        double cz = 0.0;
        for (Mob з : злые) {
            cx += з.getX() / (double)злые.size();
            cz += з.getZ() / (double)злые.size();
        }
        double ux = who.getX() - cx;
        if (Math.hypot(ux, uz = who.getZ() - cz) < 0.5) {
            ux = who.getX() - ближний.getX();
            uz = who.getZ() - ближний.getZ();
        }
        double ud = Math.max(0.01, Math.hypot(ux, uz));
        ux /= ud;
        uz /= ud;
        double надо = 0.0;
        for (Mob з : злые) {
            double вдоль = (з.getX() - cx) * ux + (з.getZ() - cz) * uz;
            double поперёк = Math.abs((з.getX() - cx) * -uz + (з.getZ() - cz) * ux);
            надо = Math.max(надо, вдоль + поперёк / Math.tan(Math.toRadians(60.0)));
        }
        BlockPos туда = BlockPos.containing((double)(cx + ux * (надо + 1.0)), (double)who.getY(), (double)(cz + uz * (надо + 1.0)));
        if ((double)ближний.distanceTo((Entity)who) <= 2.5 && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
        } else {
            who.опуститьЩит();
        }
        if (who.цельХода() != null || who.ищетДорогу()) {
            who.stop();
        }
        this.куда = null;
        if (!Fear.лицомК(who, (Entity)м, туда)) {
            this.спередиС = -1L;
            this.спередиНеДо = сейчас + 60L;
            return false;
        }
        if ((double)who.distanceTo((Entity)м) <= 2.6 && сейчас >= this.готовВ && who.hasLineOfSight((Entity)м)) {
            who.опуститьЩит();
            this.ударить(who, м, сейчас, Fight.падает(who));
        }
        return true;
    }

    private boolean вТолпе(BoryaEntity who, Mob м, double даль, long сейчас) {
        if (м instanceof Creeper) {
            this.толпаЖдётС = -1L;
            return false;
        }
        ArrayList<Mob> злые = new ArrayList<Mob>();
        Mob ближний = null;
        for (Mob з : who.враги().злые()) {
            if (!з.isAlive() || з instanceof Creeper || !Fight.наБорю(who, з) || !((double)з.distanceTo((Entity)who) <= 8.0)) continue;
            злые.add(з);
            ближний = ближний == null || з.distanceTo((Entity)who) < ближний.distanceTo((Entity)who) ? з : ближний;
        }
        if (злые.size() < 2) {
            this.толпаЖдётС = -1L;
            return false;
        }
        if ((double)ближний.distanceTo((Entity)who) < 2.0 && this.отТолпы(who, м, злые, ближний)) {
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                who.stop();
            }
            this.куда = null;
            this.толпаЖдётС = -1L;
            if (даль <= 2.6 && сейчас >= this.готовВ && who.hasLineOfSight((Entity)м)) {
                who.опуститьЩит();
                this.ударить(who, м, сейчас, Fight.падает(who));
            }
            return true;
        }
        if (даль <= 2.6) {
            this.толпаЖдётС = -1L;
            return false;
        }
        boolean движутся = false;
        for (Mob з : злые) {
            движутся |= !з.isNoAi() && Math.hypot(з.getX() - з.xo, з.getZ() - з.zo) > 0.02;
        }
        if (!движутся) {
            this.толпаЖдётС = -1L;
            return false;
        }
        if (this.толпаЖдётС < 0L) {
            this.толпаЖдётС = сейчас;
        }
        if (сейчас - this.толпаЖдётС > 60L) {
            return false;
        }
        if (who.цельХода() != null || who.ищетДорогу()) {
            who.stop();
        }
        this.куда = null;
        return true;
    }

    private boolean отТолпы(BoryaEntity who, Mob м, List<Mob> злые, Mob ближний) {
        double uz;
        double cx = 0.0;
        double cz = 0.0;
        for (Mob з : злые) {
            cx += з.getX() / (double)злые.size();
            cz += з.getZ() / (double)злые.size();
        }
        double ux = who.getX() - cx;
        if (Math.hypot(ux, uz = who.getZ() - cz) < 0.5) {
            ux = who.getX() - ближний.getX();
            uz = who.getZ() - ближний.getZ();
        }
        double ud = Math.max(0.01, Math.hypot(ux, uz));
        BlockPos туда = BlockPos.containing((double)(who.getX() + ux / ud * 2.0), (double)who.getY(), (double)(who.getZ() + uz / ud * 2.0));
        return Fear.лицомК(who, (Entity)м, туда);
    }

    private static Бок боком(BoryaEntity who, float лицом, float вперёд, int сторона) {
        Бок итог = Бок.РОВНО;
        for (int шаг = 1; шаг <= 2; ++шаг) {
            BlockPos земля = Fight.землёйПоХоду(who, лицом, вперёд, сторона, 0.8 * (double)шаг);
            if (земля == null) {
                return Бок.НЕЛЬЗЯ;
            }
            if (земля.getY() <= who.getBlockY()) continue;
            BlockPos над = who.blockPosition().above(2);
            if (!Terrain.passable((BlockGetter)who.level(), над) || !Terrain.passable((BlockGetter)who.level(), над.above())) {
                return Бок.НЕЛЬЗЯ;
            }
            итог = Бок.СТУПЕНЬКА;
        }
        return итог;
    }

    private static boolean ступенькаВпереди(BoryaEntity who, float лицом, float вперёд, int сторона) {
        BlockPos земля = Fight.землёйПоХоду(who, лицом, вперёд, сторона, 1.4);
        return земля != null && земля.getY() == who.getBlockY() + 1;
    }

    private static BlockPos землёйПоХоду(BoryaEntity who, float лицом, float вперёд, int сторона, double даль) {
        double sin = Mth.sin((float)(лицом * ((float)Math.PI / 180)));
        double cos = Mth.cos((float)(лицом * ((float)Math.PI / 180)));
        double x = (double)сторона * cos - (double)вперёд * sin;
        double z = (double)вперёд * cos + (double)сторона * sin;
        double длина = Math.max(0.01, Math.hypot(x, z));
        BlockPos земля = Spots.ground((BlockGetter)who.level(), Mth.floor((double)(who.getX() + x / длина * даль)), Mth.floor((double)(who.getZ() + z / длина * даль)), who.getBlockY(), 2, 1, who.getBbHeight());
        if (земля == null || Terrain.burning((BlockGetter)who.level(), земля) || Terrain.burning((BlockGetter)who.level(), земля.below())) {
            return null;
        }
        return земля;
    }

    private static boolean наЛинии(BoryaEntity who, Mob м) {
        Vec3 от = who.getEyePosition();
        Vec3 до = м.getEyePosition();
        for (Player ты : who.level().players()) {
            if (ты.isSpectator() || !Fight.мешает((LivingEntity)ты, от, до)) continue;
            return true;
        }
        for (LivingEntity кто : who.level().getEntitiesOfClass(LivingEntity.class, new AABB(от, до).inflate(1.0), к -> {
            Mob моб;
            return к != who && к != м && к.isAlive() && !(к instanceof Player) && (!(к instanceof Mob) || !Enemies.злой(моб = (Mob)к));
        })) {
            if (!Fight.мешает(кто, от, до)) continue;
            return true;
        }
        return false;
    }

    private static boolean мешает(LivingEntity кто, Vec3 от, Vec3 до) {
        AABB кругом = кто.getBoundingBox().inflate(0.5);
        return кругом.contains(от) || кругом.clip(от, до).isPresent();
    }

    private void выстрел(BoryaEntity who, Mob м, long сейчас) {
        who.stopUsingItem();
        this.готовВ = сейчас + 10L;
        ItemStack лук = who.getMainHandItem();
        ItemStack стрелаСтэк = new ItemStack((ItemLike)Items.ARROW).copyWithCount(1);
        AbstractArrow стрела = (AbstractArrow)new net.minecraft.world.entity.projectile.arrow.Arrow(who.level(), (LivingEntity)who, стрелаСтэк, лук);
        стрела.pickup = Снаряжение.бесконечный(лук) ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
        // Прокачка дальнего боя и навык меткости усиливают выстрел.
        double бонус = (double)who.дальнийУровень() * 0.25;
        if (net.donila.friend.skills.OpenSkills.открыт("fight", "меткость")) {
            бонус += 1.0;
        }
        // Базовая формула урона стрелы — 2 * множитель; прибавка бонуса к урону
        // эквивалентна множителю 1 + бонус / 2.
        стрела.setBaseDamageFromMob((float)(1.0 + бонус / 2.0));
        who.засчитатьДальнийВыстрел();
        double кудаX = м.getX() - who.getX();
        double кудаZ = м.getZ() - who.getZ();
        double вдаль = Math.max(0.01, Math.hypot(кудаX, кудаZ));
        стрела.snapTo(who.getX() + кудаX / вдаль * 0.5, who.getEyeY() - 0.2, who.getZ() + кудаZ / вдаль * 0.5);
        кудаX = м.getX() - стрела.getX();
        кудаZ = м.getZ() - стрела.getZ();
        стрела.shoot(кудаX, м.getY(0.3333) - стрела.getY() + Math.hypot(кудаX, кудаZ) * 0.2, кудаZ, 1.6f, 2.0f);
        who.playSound(SoundEvents.ARROW_SHOOT, 1.0f, 1.0f / (who.getRandom().nextFloat() * 0.4f + 0.8f));
        who.level().addFreshEntity((Entity)стрела);
        Снаряжение.минусСтрела(who, лук);
        лук.hurtAndBreak(1, (LivingEntity)who, EquipmentSlot.MAINHAND);
        if (who.getMainHandItem().isEmpty()) {
            McFriend.LOGGER.info("Боря: лук сломался");
            Remark.сказать(who, Lines.БОЙ_СЛОМАЛОСЬ, this, Set.of("лук"));
        } else if (!Снаряжение.естьСтрелы(who)) {
            McFriend.LOGGER.info("Боря: стрелы кончились");
            Remark.сказать(who, Lines.БОЙ_СТРЕЛ_НЕТ, this);
        }
        БОРЯ_БИЛ.put(м.getUUID(), who);
        this.побил(м);
        this.мойУрон.merge(м.getUUID(), Float.valueOf(3.0f), Float::sum);
        this.бил = true;
        ++this.ударов;
    }

    private void подойти(BoryaEntity who, Mob м, long сейчас) {
        boolean уехал;
        boolean щит;
        if (this.доставалС < 0L) {
            this.доставалС = сейчас;
        }
        if (сейчас - this.доставалС > 200L) {
            McFriend.LOGGER.info("Боря: драка — {} не достать, бросаю", м.getName().getString());
            this.неБратьсяДо = сейчас + 100L;
            this.кончилось = true;
            return;
        }
        BlockPos там = м.blockPosition();
        boolean стрелок = Enemies.стрелок(м);
        boolean наНего = Fight.наБорю(who, м);
        boolean bl = щит = стрелок && Снаряжение.умеетЩит(who);
        if (щит && наНего && (Fight.целится(м) || Fight.летит(who, м)) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
        } else if (!стрелок && наНего && (double)who.distanceTo((Entity)м) <= 4.0 && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
            who.поднятьЩит();
        } else {
            who.опуститьЩит();
        }
        boolean bl2 = уехал = this.куда == null || там.distSqr((Vec3i)this.куда) > 2.25;
        if (уехал && сейчас - this.послалВ >= 10L) {
            this.послалВ = сейчас;
            this.куда = там;
            who.hurry(true);
            who.догоняет((double)who.distanceTo((Entity)м) > 6.0);
            who.WalkTo(там);
        }
    }

    private boolean прыгнуть(BoryaEntity who, Mob м, long сейчас) {
        Creeper крипер;
        if (!Снаряжение.умеетПрыжок(who) || сейчас < this.безПрыжкаДо || !who.onGround() || who.isInWater() || who.isInLava() || who.onClimbable()) {
            return false;
        }
        if (м instanceof Creeper && Enemies.шипит((Mob)(крипер = (Creeper)м)) && !Fight.успеет(who, крипер, 12)) {
            return false;
        }
        double шёл = Fight.шёлКБоре(who, м);
        if (Fight.поЗемле((LivingEntity)who, (LivingEntity)м) - шёл * 6.0 > 2.6 || Fight.достанет(who, м, Fight.шагКБоре(who, м, шёл))) {
            return false;
        }
        for (Mob з : who.враги().злые()) {
            if (з == м || !з.isAlive() || !Fight.наБорю(who, з) || !Fight.достанет(who, з, Fight.шагКБоре(who, з, Fight.шёлКБоре(who, з)))) continue;
            return false;
        }
        BlockPos над = who.blockPosition().above(2);
        if (!Terrain.passable((BlockGetter)who.level(), над) || !Terrain.passable((BlockGetter)who.level(), над.above())) {
            return false;
        }
        who.setSprinting(false);
        who.setDeltaMovement(0.0, who.getDeltaMovement().y, 0.0);
        this.отходит = 0;
        who.getJumpControl().jump();
        this.прыгнулВ = сейчас;
        this.прыгнулНа = who.blockPosition();
        return true;
    }

    private static boolean падает(BoryaEntity who) {
        return Снаряжение.умеетПрыжок(who) && !who.onGround() && who.getDeltaMovement().y < 0.0 && !who.isInWater() && !who.onClimbable();
    }

    private boolean вПрыжке(BoryaEntity who, Mob м, long сейчас) {
        if (who.onGround()) {
            return сейчас - this.прыгнулВ <= 2L;
        }
        if (сейчас - this.прыгнулВ > 16L) {
            this.прыгнулВ = -1L;
            return false;
        }
        if (сейчас >= this.готовВ && who.getDeltaMovement().y < 0.0 && Fight.поЗемле((LivingEntity)who, (LivingEntity)м) <= 3.0 && who.hasLineOfSight((Entity)м)) {
            who.опуститьЩит();
            this.прыгнулВ = -1L;
            this.ударить(who, м, сейчас, true);
            Fear.назадВПрыжке(who, (Entity)м, this.прыгнулНа);
        }
        return true;
    }

    private static double шёлКБоре(BoryaEntity who, Mob м) {
        double dx = who.getX() - м.getX();
        double dz = who.getZ() - м.getZ();
        double даль = Math.max(0.01, Math.hypot(dx, dz));
        return ((м.getX() - м.xo) * dx + (м.getZ() - м.zo) * dz) / даль;
    }

    private static double шагКБоре(BoryaEntity who, Mob м, double шёл) {
        if (м.isNoAi() || Threat.наКого(м) != who) {
            return шёл;
        }
        double скорость = м.getAttributeValue(Attributes.MOVEMENT_SPEED);
        return Math.max(шёл, 2.158 * скорость * скорость);
    }

    private static boolean достанет(BoryaEntity who, Mob м, double шаг) {
        double dx = who.getX() - м.getX();
        double dz = who.getZ() - м.getZ();
        double даль = Math.max(0.01, Math.hypot(dx, dz));
        double сдвиг = Math.max(0.0, Math.min(даль, шаг * 6.0));
        double вбок = Math.sqrt(2.04) - 0.6 + 0.15;
        return м.getBoundingBox().move(dx / даль * сдвиг, 0.0, dz / даль * сдвиг).inflate(вбок, 0.0, вбок).intersects(who.getBoundingBox());
    }

    private static double поЗемле(LivingEntity кто, LivingEntity до) {
        return Math.hypot(до.getX() - кто.getX(), до.getZ() - кто.getZ());
    }

    private void ударить(BoryaEntity who, Mob м, long сейчас, boolean вПрыжке) {
        Player на;
        LivingEntity livingEntity;
        this.готовВ = сейчас + 12L;
        this.отходит = 8;
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        float было = м.getHealth();
        ItemStack меч = who.getMainHandItem();
        boolean мечом = Снаряжение.ступеньМеча(меч) > 0;
        boolean булава = мечом && net.donila.friend.item.ItemKinds.mace(меч.getItem());
        float сила = мечом ? Снаряжение.урон(меч, (Entity)м) : 2.0f;
        boolean размах = мечом && !булава && Снаряжение.умеетРазмах(who);
        float урон = сила;
        boolean смэш = false;
        if (булава) {
            float падение = (float)Math.max(who.fallDistance, вПрыжке ? 2.0f : 0.0f);
            if (падение > 1.5f) {
                float бонус;
                if (падение <= 3.0f) {
                    бонус = 4.0f * падение;
                } else if (падение <= 8.0f) {
                    бонус = 12.0f + 2.0f * (падение - 3.0f);
                } else {
                    бонус = 22.0f + (падение - 8.0f);
                }
                бонус += (float)net.donila.friend.item.Чары.уровень(меч, (net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment>)net.minecraft.world.item.enchantment.Enchantments.DENSITY) * падение;
                урон = сила + бонус;
                смэш = true;
            } else if (вПрыжке) {
                урон = сила * 1.5f;
            }
        } else if (вПрыжке) {
            урон = сила * 1.5f;
        }
        БОРЯ_БИЛ.put(м.getUUID(), who);
        boolean крипер = м instanceof Creeper;
        if (крипер) {
            this.отскокДо = сейчас + 30L;
        }
        Player былНа = (livingEntity = Threat.наКого(м)) instanceof Player ? (на = (Player)livingEntity) : null;
        boolean попал = м.hurtOrSimulate(who.damageSources().mobAttack((LivingEntity)who), урон);
        ActionLog.бьёт(who, (Entity)м, попал, было, м.getHealth(), вПрыжке || смэш);
        if (попал) {
            Fight.големНаТебе(м, былНа);
        }
        if (попал) {
            Level Level;
            if (крипер) {
                м.knockback(0.5, who.getX() - м.getX(), who.getZ() - м.getZ(), who.damageSources().mobAttack((LivingEntity)who), 0.0f);
            }
            who.setLastHurtMob((Entity)м); who.onAttack();
            if (смэш && (Level = who.level()) instanceof ServerLevel) {
                ServerLevel мир = (ServerLevel)Level;
                мир.getChunkSource().sendToTrackingPlayers((Entity)who, (Packet)new ClientboundAnimatePacket((Entity)м, 4));
                who.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.0f, 1.0f);
                this.порывВетра(who, меч);
            } else if (вПрыжке && (Level = who.level()) instanceof ServerLevel) {
                ServerLevel мир = (ServerLevel)Level;
                мир.getChunkSource().sendToTrackingPlayers((Entity)who, (Packet)new ClientboundAnimatePacket((Entity)м, 4));
                who.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1.0f, 1.0f);
            } else {
                who.playSound(мечом ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, 1.0f, 1.0f);
            }
            this.мойУрон.merge(м.getUUID(), Float.valueOf(Math.max(0.0f, было - м.getHealth())), Float::sum);
            this.побил(м);
            this.бил = true;
            ++this.ударов;
            if (размах) {
                this.размах(who, м, сила);
            }
            if (мечом) {
                меч.hurtAndBreak(1, (LivingEntity)who, EquipmentSlot.MAINHAND);
                if (who.getMainHandItem().isEmpty()) {
                    McFriend.LOGGER.info("Боря: меч сломался");
                    java.util.HashSet<String> метки = new java.util.HashSet<String>();
                    метки.add("меч");
                    if (булава) {
                        метки.add("булава");
                    }
                    Remark.сказать(who, Lines.БОЙ_СЛОМАЛОСЬ, this, метки);
                    who.снаряжение().достатьМеч(who, (Entity)м);
                }
            }
        }
    }

    /**
     * «Порыв ветра» на булаве: после удара сверху Борю подбрасывает, и он может
     * ударить ещё раз с высоты. Раньше чары просто лежали на предмете и ничего
     * не делали — игрок жаловался, что булава «не работает».
     */
    private void порывВетра(BoryaEntity who, ItemStack меч) {
        int уровень = net.donila.friend.item.Чары.уровень(меч,
            (net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment>)net.minecraft.world.item.enchantment.Enchantments.WIND_BURST);
        if (уровень <= 0 || !(who.level() instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)who.level();
        BlockPos под = who.blockPosition();
        // Не подбрасываем над пустотой и в низком потолке: иначе Боря
        // шлёпнется с высоты, и это будет уже не приём, а членовредительство.
        if (who.getY() - мир.getMinY() < 8
            || !мир.getBlockState(под.below()).isRedstoneConductor(мир, под.below())) {
            return;
        }
        for (int вверх = 1; вверх <= 2; ++вверх) {
            if (!мир.getBlockState(под.above(вверх)).isAir()) {
                return;
            }
        }
        who.setDeltaMovement(who.getDeltaMovement().x, 0.35 + 0.18 * уровень, who.getDeltaMovement().z);
        who.syncVelocity = true;
        who.fallDistance = 0.0f;
        who.playSound(SoundEvents.MACE_SMASH_AIR, 1.0f, 1.0f);
        мир.sendParticles(ParticleTypes.GUST, who.getX(), who.getY(), who.getZ(), 12, 0.4, 0.2, 0.4, 0.1);
        // Маршрут, построенный по земле, после подброса неактуален.
        who.пересчитатьПуть();
        McFriend.LOGGER.info("Боря: порыв ветра {} — подбросило", уровень);
    }

    private void размах(BoryaEntity who, Mob м, float сила) {
        boolean задел = false;
        for (Mob другой2 : who.level().getEntitiesOfClass(Mob.class, м.getBoundingBox().inflate(1.0, 0.25, 1.0), д -> д != м && д.isAlive() && Enemies.злой(д))) {
            Player тот;
            Player другойНа;
            LivingEntity на = Threat.наКого(другой2);
            if (на != who && !(на instanceof Player) || who.distanceToSqr((Entity)другой2) > 9.0) continue;
            float было = другой2.getHealth();
            БОРЯ_БИЛ.put(другой2.getUUID(), who);
            LivingEntity livingEntity = Threat.наКого(другой2);
            Player Player = другойНа = livingEntity instanceof Player ? (тот = (Player)livingEntity) : null;
            if (!другой2.hurtOrSimulate(who.damageSources().mobAttack((LivingEntity)who), сила / 2.0f)) continue;
            Fight.големНаТебе(другой2, другойНа);
            другой2.knockback(0.4, who.getX() - другой2.getX(), who.getZ() - другой2.getZ(), who.damageSources().mobAttack((LivingEntity)who), 0.0f);
            this.мойУрон.merge(другой2.getUUID(), Float.valueOf(Math.max(0.0f, было - другой2.getHealth())), Float::sum);
            this.побил(другой2);
            задел = true;
        }
        if (задел && who.level() instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)who.level();
            double кудаX = м.getX() - who.getX();
            double кудаZ = м.getZ() - who.getZ();
            double даль = Math.max(0.01, Math.hypot(кудаX, кудаZ));
            who.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
            мир.sendParticles((ParticleOptions)ParticleTypes.SWEEP_ATTACK, who.getX() + кудаX / даль, who.getY(0.5), who.getZ() + кудаZ / даль, 0, кудаX / даль, 0.0, кудаZ / даль, 0.0);
        }
    }

    private boolean задел(BoryaEntity who, Mob м, long сейчас) {
        if (!this.бил || !(Threat.наКого(м) instanceof Player) || !Уверенность.вплотную(м) || м.getAttribute(Attributes.ATTACK_DAMAGE) == null || Fight.големЦел(м)) {
            return false;
        }
        if (this.задетьВ < 0L) {
            this.задетьВ = сейчас + 60L + (long)who.getRandom().nextInt(41);
        }
        if (сейчас < this.задетьВ) {
            return false;
        }
        this.задетьВ = сейчас + 60L + (long)who.getRandom().nextInt(41);
        float угол = (float)(Math.atan2(who.getZ() - м.getZ(), who.getX() - м.getX()) * 180.0 / Math.PI) - 90.0f;
        м.setYRot(угол);
        м.setYHeadRot(угол);
        м.setYBodyRot(угол);
        м.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        boolean попал = м.doHurtTarget((ServerLevel)who.level(), (Entity)who);
        McFriend.LOGGER.info("Боря: {} на тебе задел меня, попал {}, здоровье {}", new Object[]{м.getName().getString(), попал, String.format(Locale.ROOT, "%.1f", Float.valueOf(who.getHealth()))});
        return попал;
    }

    static boolean големЦел(Mob м) {
        return м instanceof IronGolem && м.getHealth() > м.getMaxHealth() / 2.0f;
    }

    private static void големНаТебе(Mob м, Player былНа) {
        if (былНа == null || !былНа.isAlive() || !Fight.големЦел(м)) {
            return;
        }
        м.setLastHurtByMob((LivingEntity)былНа);
        if (м instanceof NeutralMob) {
            NeutralMob злится = (NeutralMob)м;
            злится.setPersistentAngerTarget((net.minecraft.world.entity.EntityReference)net.minecraft.world.entity.EntityReference.of(былНа.getUUID()));
        }
        м.setTarget((LivingEntity)былНа);
    }

    private void вражда(BoryaEntity who, Mob м, long сейчас) {
        LivingEntity должен;
        boolean заТобой;
        Player ты = who.level().getNearestPlayer((Entity)who, 32.0);
        float мой = this.мойУрон.getOrDefault(м.getUUID(), Float.valueOf(0.0f)).floatValue();
        float твой = ты == null ? 0.0f : ТВОЙ_УРОН.getOrDefault(м.getUUID(), Float.valueOf(0.0f)).floatValue();
        boolean bl = заТобой = this.изЗаСпины && ты != null && !ты.getAbilities().invulnerable && ты.isAlive() && !ты.isRemoved();
        if (мой <= 0.0f && твой <= 0.0f && !заТобой) {
            this.наКого = Threat.наКого(м);
            return;
        }
        должен = твой > мой || заТобой ? ты : who;
        if (должен == who && ты != null && Fight.големЦел(м)) {
            должен = ты;
        }
        if (заТобой) {
            for (Mob другой : who.враги().злые()) {
                if (другой == м || !другой.isAlive() || другой.getTarget() != who || !Уверенность.вплотную(другой)) continue;
                другой.setTarget((LivingEntity)ты);
            }
        }
        if (должен != this.наКого) {
            boolean заСпиной;
            boolean bl2 = заСпиной = ты != null && (double)who.distanceTo((Entity)ты) < 3.0;
            if (this.наКого == null || !this.наКого.isAlive() || сейчас - this.переключилВ >= (long)(заСпиной ? 20 : 100)) {
                this.наКого = должен;
                this.переключилВ = сейчас;
            }
        }
        if (this.наКого != null && this.наКого.isAlive() && м.getTarget() != this.наКого) {
            м.setTarget(this.наКого);
        }
    }

    private void победил(BoryaEntity who) {
        this.кончилось = true;
        boolean ещё = this.изЗаСпины && !Fight.злыхНет(who);
        double былоТруднее = this.труднее;
        if (this.бил && !this.криперРванул) {
            boolean вместе = this.цель != null && ТВОЙ_УРОН.containsKey(this.цель.getUUID());
            McFriend.LOGGER.info("Боря: драка кончилась, ударов {}, злых {}, здоровье {}{}", new Object[]{this.ударов, this.битые.size(), String.format(Locale.ROOT, "%.1f", Float.valueOf(who.getHealth())), вместе ? ", вместе с тобой" : ""});
            HashSet<String> метки = new HashSet<String>();
            метки.add(Уверенность.тон(this.труднее));
            метки.add(this.битые.size() > 1 ? "много злых" : "один злой");
            if (вместе) {
                метки.add("вместе");
            }
            if (this.группыБитых.size() == 1 && (this.группыБитых.contains("крипер") || this.группыБитых.contains("скелет") || this.группыБитых.contains("ведьма"))) {
                метки.addAll(this.группыБитых);
            }
            if (this.группыБитых.size() == 1 && this.группыБитых.contains("ведьма")) {
                Remark.сказать(who, Lines.БОЙ_ПОБЕДИЛ, this, метки, Set.of("ведьма"));
            } else {
                Remark.сказать(who, Lines.БОЙ_ПОБЕДИЛ, this, метки);
            }
        }
        this.забыть();
        this.изЗаСпины = ещё;
        if (ещё) {
            this.труднее = былоТруднее;
        } else {
            this.забытьБитых();
        }
    }

    private static boolean злыхНет(BoryaEntity who) {
        return who.враги().злые().stream().noneMatch(м -> м.isAlive() && (double)м.distanceTo((Entity)who) <= 40.0);
    }

    private void бросил(BoryaEntity who, Mob м, boolean отУдара) {
        this.кончилось = true;
        long сейчас = who.level().getGameTime();
        this.неБратьсяДо = сейчас + 100L;
        this.бежитЗаСпинуС = сейчас;
        HashSet<String> метки = new HashSet<String>(Enemies.про(м));
        метки.add(отУдара || who.getHealth() < who.getMaxHealth() * 0.6f ? "ранен" : "ещё");
        boolean помогал = this.бил && ТВОЙ_УРОН.containsKey(м.getUUID());
        McFriend.LOGGER.info("Боря: бросаю драку — сумма {} из {}, здоровье {}", new Object[]{String.format(Locale.ROOT, "%.1f", Уверенность.сумма(who, м)), String.format(Locale.ROOT, "%.1f", Уверенность.запас(who)), String.format(Locale.ROOT, "%.1f", Float.valueOf(who.getHealth()))});
        Remark.сказать(who, помогал ? Lines.БОЙ_ИЗВИНИ : Lines.БОЙ_БРОСАЮ, this, метки);
        double былоТруднее = Math.min(this.труднее, Уверенность.сильнее(who, м));
        this.забыть();
        this.труднее = былоТруднее;
        this.изЗаСпины = true;
    }

    private void забыть() {
        this.цель = null;
        this.бил = false;
        this.криперРванул = false;
        this.отскокСказанПро = null;
        this.щитСказанПро = null;
        this.летятВБорю.clear();
        this.труднее = Double.MAX_VALUE;
        this.ударов = 0;
        this.наКого = null;
        this.мойУрон.clear();
        this.задетьВ = -1L;
        this.фразаДракиВ = -1L;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончилось;
    }

    @Override
    public void end(BoryaEntity who) {
        this.сбилиВ = !this.кончилось && who.tasks().вытесняет() == null ? who.level().getGameTime() : -1L;
        this.доСмерти = false;
        if (who.isUsingItem()) {
            who.stopUsingItem();
        }
        who.дерётся(false);
        who.безЛопаты(false);
        who.hurry(false);
        who.догоняет(false);
        who.eyes().отпустить();
        if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
            who.stop();
        }
    }

    static {
        БОРЯ_БИЛ = new ConcurrentHashMap<UUID, BoryaEntity>();
        ТВОЙ_УРОН = new ConcurrentHashMap<UUID, Float>();
        КРИПЕР_ДРАКИ = new ConcurrentHashMap<UUID, Long>();
    }

    private static enum Бок {
        НЕЛЬЗЯ,
        РОВНО,
        СТУПЕНЬКА;

    }
}

