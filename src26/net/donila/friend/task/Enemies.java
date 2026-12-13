/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Уверенность;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class Enemies {
    static final int КАЖДЫЕ = 5;
    public static final double ВИДНО = 32.0;
    static final double СЛЫШНО = 16.0;
    static final double ИЩЕТ = 48.0;
    static final int ПОМНИТ = 200;
    static final int ПОДХОДИТ_ЗА = 20;
    static final double ПОДХОДИТ_НА = 0.6;
    static final int ЗАБЫЛ = 600;
    static final int ОГЛЯДЫВАЕТСЯ_НЕ_ЧАЩЕ = 200;
    static final int СТОРОНИТСЯ_НЕ_ЧАЩЕ = 300;
    static final double ПРИСМАТРИВАЕТ = 16.0;
    static final double СЗАДИ_БЛИЖЕ = 6.0;
    static final double СЗАДИ_УГОЛ = 100.0;
    static final int ОБОРАЧИВАЕТСЯ_ЗА_ТЕБЯ = 30;
    static final int ДЕРЁШЬСЯ = 60;
    public static final int РЕАКЦИЯ = 4;
    static final int ВЗГЛЯД_ОПАЗДЫВАЕТ = 2;
    static final double СТЕРЕЧЬ = 32.0;
    static final double СТЕРЕЧЬ_ДРУГОГО = 3.0;
    static final int НЕ_ВИДНО_ТЕБЯ = 40;
    static final int ПОГЛЯДЫВАЕТ_НА = 20;
    static final int ПОГЛЯДЫВАЕТ_ПАУЗА = 80;
    static final double СПОКОЕН_ДАЛЬШЕ = 10.0;
    private final List<Mob> злые = new ArrayList<Mob>();
    private final Map<UUID, Long> видел = new HashMap<UUID, Long>();
    private final Map<UUID, Long> слышал = new HashMap<UUID, Long>();
    private final Map<UUID, Long> засчитан = new HashMap<UUID, Long>();
    private final Map<UUID, Long> заметил = new HashMap<UUID, Long>();
    private final Map<UUID, Long> оглядывался = new HashMap<UUID, Long>();
    private final Map<UUID, Long> сторонился = new HashMap<UUID, Long>();
    private final Map<UUID, Long> предупредил = new HashMap<UUID, Long>();
    private final Map<UUID, Long> увиделСзади = new HashMap<UUID, Long>();
    private final Map<UUID, Long> обернулсяЗаТебя = new HashMap<UUID, Long>();
    private final Map<UUID, Long> тыБил = new HashMap<UUID, Long>();
    private final Map<UUID, Long> заТебя = new HashMap<UUID, Long>();
    private final Set<UUID> испугалсяЗаТебя = new HashSet<UUID>();
    private final Map<UUID, Long> впервые = new HashMap<UUID, Long>();
    private final Map<UUID, Long> шипитС = new HashMap<UUID, Long>();
    private final Map<UUID, Long> нацелилсяС = new HashMap<UUID, Long>();
    private final Map<UUID, Vec3> гдеБыл = new HashMap<UUID, Vec3>();
    private final Map<UUID, Long> когдаБыл = new HashMap<UUID, Long>();
    private final Map<UUID, Long> подходил = new HashMap<UUID, Long>();
    private Mob стережёт;
    private long невидноС = -1L;
    private Mob поглядываетНа;
    private long поглядываетС;
    private boolean пауза;
    private long последнийРаз = -4611686018427387904L;
    private long убит = -4611686018427387904L;
    private long сейчас;
    static final double ЗАПАС = 1.0;
    public static final List<String> ПРИМЕТЫ = List.of("арбалет", "топор", "зелёный", "утопленник", "вызыватель", "трезубец");
    public static final List<String> ГРУППЫ = List.of("зомби", "скелет", "паук", "крипер", "ведьма", "разбойник", "слизень", "эндермен", "фантом", "зверь");
    static final double НОРА_НИЖЕ = 3.0;
    private Vec3 стонГде;
    private long стонВ = Long.MIN_VALUE;
    private boolean тыДрался;
    static final double ДРАКА_РЯДОМ = 8.0;

    public void tick(BoryaEntity who) {
        UUID кто;
        if (who.level().isClientSide() || !who.isAlive()) {
            return;
        }
        this.сейчас = who.level().getGameTime();
        for (Mob м22 : this.злые) {
            кто = м22.getUUID();
            if (м22.isAlive() && Enemies.шипит(м22)) {
                this.шипитС.putIfAbsent(кто, this.сейчас);
            } else {
                this.шипитС.remove(кто);
            }
            if (м22.isAlive() && Threat.наКого(м22) == who) {
                this.нацелилсяС.putIfAbsent(кто, this.сейчас);
                continue;
            }
            this.нацелилсяС.remove(кто);
        }
        this.присмотр(who);
        this.стеречьГлазами(who);
        if (who.tickCount % 5 != 0) {
            return;
        }
        for (Mob м22 : this.злые) {
            if (!м22.isDeadOrDying()) continue;
            this.убит = this.сейчас;
        }
        this.злые.clear();
        if (who.погиб() || who.isSleeping()) {
            this.стережёт = null;
            this.невидноС = -1L;
            return;
        }
        for (Mob м22 : who.level().getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(48.0), м -> Enemies.злой(м) && м.distanceToSqr((Entity)who) <= 2304.0)) {
            this.злые.add(м22);
            кто = м22.getUUID();
            double даль = м22.distanceTo((Entity)who);
            boolean знал = this.знаетСразу(кто);
            if (даль <= 32.0 && !м22.isInvisible() && Sights.видитЧастьСпереди((Entity)who, (Entity)м22)) {
                this.видел.put(кто, this.сейчас);
                if (даль <= 16.0 || Threat.наКого(м22) != null) {
                    this.последнийРаз = this.сейчас;
                }
            }
            if (даль <= 16.0 && Enemies.шипит(м22)) {
                this.слышал.put(кто, this.сейчас);
                this.последнийРаз = this.сейчас;
            }
            if (даль <= 16.0 && м22 instanceof Голос) {
                Голос голос = (Голос)м22;
                long звук = голос.mcfriend$звучал();
                Long был = this.засчитан.get(кто);
                if (звук > Long.MIN_VALUE && (был == null || звук > был) && this.сейчас - звук <= 10L) {
                    this.засчитан.put(кто, звук);
                    this.слышал.put(кто, this.сейчас);
                    this.последнийРаз = this.сейчас;
                    this.стонГде = м22.getEyePosition();
                    this.стонВ = this.сейчас;
                }
            }
            this.узнал(кто, знал);
            this.замеритьХод(who, м22, кто);
        }
        LivingEntity обидчик = who.getLastHurtByMob();
        Mob м22;
        if (обидчик instanceof Mob && Enemies.злой(м22 = (Mob)обидчик) && who.tickCount - who.getLastHurtByMobTimestamp() <= 10) {
            boolean знал = this.знаетСразу(м22.getUUID());
            this.видел.put(м22.getUUID(), this.сейчас);
            this.последнийРаз = this.сейчас;
            this.узнал(м22.getUUID(), знал);
            if (!this.злые.contains(м22)) {
                this.злые.add(м22);
            }
        }
        this.забыть();
        this.выбратьКогоСтеречь(who);
    }

    private void узнал(UUID кто, boolean знал) {
        if (!знал && this.знаетСразу(кто)) {
            this.впервые.put(кто, this.сейчас - 2L);
        }
    }

    private void забыть() {
        this.видел.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.слышал.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.засчитан.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.заметил.keySet().removeIf(кто -> !this.видел.containsKey(кто));
        this.оглядывался.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.сторонился.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.предупредил.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.увиделСзади.keySet().removeIf(кто -> !this.видел.containsKey(кто));
        this.обернулсяЗаТебя.values().removeIf(когда -> this.сейчас - когда > 200L);
        this.тыБил.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.заТебя.values().removeIf(когда -> this.сейчас - когда > 600L);
        this.испугалсяЗаТебя.removeIf(кто -> !this.заТебя.containsKey(кто));
        this.впервые.keySet().removeIf(кто -> !this.видел.containsKey(кто) && !this.слышал.containsKey(кто));
        HashSet<UUID> рядом = new HashSet<UUID>();
        for (Mob м : this.злые) {
            рядом.add(м.getUUID());
        }
        this.шипитС.keySet().retainAll(рядом);
        this.нацелилсяС.keySet().retainAll(рядом);
        this.гдеБыл.keySet().retainAll(рядом);
        this.когдаБыл.keySet().retainAll(рядом);
        this.подходил.keySet().retainAll(рядом);
    }

    private void замеритьХод(BoryaEntity who, Mob м, UUID кто) {
        Long когда = this.когдаБыл.get(кто);
        if (когда != null && this.сейчас - когда < 20L) {
            return;
        }
        Vec3 был = this.гдеБыл.get(кто);
        if (когда != null && был != null && this.сейчас - когда <= 40L) {
            double шагнул;
            double кZ;
            double кX = who.getX() - был.x;
            double длина = Math.hypot(кX, кZ = who.getZ() - был.z);
            double d = шагнул = длина < 0.01 ? 0.0 : ((м.getX() - был.x) * кX + (м.getZ() - был.z) * кZ) / длина;
            if (шагнул >= 0.6) {
                this.подходил.put(кто, this.сейчас);
            } else {
                this.подходил.remove(кто);
            }
        }
        this.гдеБыл.put(кто, м.position());
        this.когдаБыл.put(кто, this.сейчас);
    }

    public boolean подходит(Mob м) {
        Long когда = this.подходил.get(м.getUUID());
        return когда != null && this.сейчас - когда <= 40L;
    }

    public Mob подходит(BoryaEntity who, double радиус) {
        Mob ближний = null;
        double ближе = радиус * радиус;
        for (Mob м : this.злые) {
            double даль;
            if (!м.isAlive() || !this.видит(м) || !this.подходит(м) || !((даль = м.distanceToSqr((Entity)who)) <= ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public static boolean ближеДругой(Mob моб, LivingEntity цель, TargetingConditions условия) {
        LivingEntity другой;
        double x = моб.getX();
        double y = моб.getEyeY();
        double z = моб.getZ();
        if (цель instanceof BoryaEntity) {
            BoryaEntity боря2 = (BoryaEntity)цель;
            if (Foe.бежитКТебе(боря2)) {
                return false;
            }
            другой = Enemies.ближайший(моб.level(), моб.level().players(), условия, (LivingEntity)моб, x, y, z);
        } else if (цель instanceof Player) {
            double даль = моб.getAttributeValue(Attributes.FOLLOW_RANGE);
            List<BoryaEntity> бори = моб.level().getEntitiesOfClass(BoryaEntity.class, моб.getBoundingBox().inflate(даль, 4.0, даль), боря -> Foe.прячетсяЗа(боря) == null);
            другой = Enemies.ближайший(моб.level(), бори, условия, (LivingEntity)моб, x, y, z);
        } else {
            return false;
        }
        return другой != null && Math.sqrt(другой.distanceToSqr(x, y, z)) < Math.sqrt(цель.distanceToSqr(x, y, z)) - 1.0;
    }

    /**
     * 26.3 удалил {@code EntityGetter#getClosestEntity}/{@code getClosestPlayer}. Здесь тот же обход:
     * выигрывает первый прошедший {@code TargetingConditions} кандидат с наименьшим квадратом
     * расстояния до точки поиска.
     */
    public static <T extends LivingEntity> T ближайший(net.minecraft.world.level.Level мир, List<? extends T> кто, TargetingConditions условия, LivingEntity ищущий, double x, double y, double z) {
        if (!(мир instanceof net.minecraft.server.level.ServerLevel)) {
            return null;
        }
        net.minecraft.server.level.ServerLevel сервер = (net.minecraft.server.level.ServerLevel)мир;
        T лучший = null;
        double ближе = -1.0;
        for (T кандидат : кто) {
            if (!условия.test(сервер, кандидат, ищущий)) continue;
            double d = кандидат.distanceToSqr(x, y, z);
            if (лучший != null && d >= ближе) continue;
            лучший = кандидат;
            ближе = d;
        }
        return лучший;
    }

    public static boolean злой(Mob м) {
        NeutralMob нейтральный;
        if (!м.isAlive() || м.isRemoved()) {
            return false;
        }
        if (м.entityTags().contains("mcfriend_povtor")) {
            return false;
        }
        if (Threat.угроза((Entity)м)) {
            return true;
        }
        if (!(м instanceof Enemy)) {
            return false;
        }
        return !(м instanceof NeutralMob) || (нейтральный = (NeutralMob)м).isAngry();
    }

    static boolean невраждебенСейчас(Mob м) {
        return м instanceof Spider && Threat.наКого(м) == null && м.getLightLevelDependentMagicValue() >= 0.5f;
    }

    public boolean знает(Mob м) {
        return this.знаетСразу(м.getUUID()) && this.отозвался(this.впервые, м);
    }

    private boolean знаетСразу(UUID кто) {
        Long в = this.видел.get(кто);
        Long с = this.слышал.get(кто);
        return в != null && this.сейчас - в <= 200L || с != null && this.сейчас - с <= 200L;
    }

    private boolean отозвался(Map<UUID, Long> с, Mob м) {
        Long когда = с.get(м.getUUID());
        return когда == null || this.сейчас - когда >= 4L;
    }

    public boolean помнит(UUID кто) {
        return this.видел.containsKey(кто) || this.слышал.containsKey(кто);
    }

    public boolean видит(Mob м) {
        Long в = this.видел.get(м.getUUID());
        return в != null && this.сейчас - в <= 5L && this.отозвался(this.впервые, м);
    }

    public Mob нацелился(BoryaEntity who) {
        Mob ближний = null;
        double ближе = Double.MAX_VALUE;
        for (Mob м : this.злые) {
            double даль;
            if (!м.isAlive() || Threat.наКого(м) != who || !this.знает(м) || !this.отозвался(this.нацелилсяС, м) || !((даль = м.distanceToSqr((Entity)who)) < ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public static String группа(Mob м) {
        if (м instanceof Zombie) {
            return "зомби";
        }
        if (м instanceof AbstractSkeleton) {
            return "скелет";
        }
        if (м instanceof Spider) {
            return "паук";
        }
        if (м instanceof Creeper) {
            return "крипер";
        }
        if (м instanceof Witch) {
            return "ведьма";
        }
        if (м instanceof Raider && !(м instanceof Ravager)) {
            return "разбойник";
        }
        if (м instanceof Slime) {
            return "слизень";
        }
        if (м instanceof Enderman) {
            return "эндермен";
        }
        if (м instanceof Phantom) {
            return "фантом";
        }
        return м instanceof Enemy ? "" : "зверь";
    }

    public static Set<String> про(Mob м) {
        String группа;
        String string = группа = м == null ? "" : Enemies.группа(м);
        if (группа.isEmpty()) {
            return Set.of();
        }
        HashSet<String> метки = new HashSet<String>();
        метки.add(группа);
        if (м instanceof Pillager) {
            метки.add("арбалет");
        } else if (м instanceof Vindicator) {
            метки.add("топор");
        } else if (м.getType() == net.minecraft.world.entity.EntityTypes.ZOMBIE || м.getType() == net.minecraft.world.entity.EntityTypes.ZOMBIE_VILLAGER) {
            метки.add("зелёный");
        } else if (м instanceof Drowned) {
            метки.add("утопленник");
        } else if (м instanceof Evoker) {
            метки.add("вызыватель");
        }
        if ((м.getMainHandItem().getItem() == Items.TRIDENT)) {
            метки.add("трезубец");
        }
        return метки;
    }

    public static boolean шипит(Mob м) {
        Creeper крипер;
        return м instanceof Creeper && (крипер = (Creeper)м).isAlive() && (крипер.getSwellDir() > 0 || крипер.isIgnited());
    }

    public Mob шипит(BoryaEntity who, double радиус) {
        Mob ближний = null;
        double ближе = радиус * радиус;
        for (Mob м : this.злые) {
            double даль;
            if (!Enemies.шипит(м) || !this.знает(м) || !this.отозвался(this.шипитС, м) || !((даль = м.distanceToSqr((Entity)who)) <= ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public static boolean стрелок(Mob м) {
        if (!(м instanceof RangedAttackMob)) {
            return false;
        }
        return м instanceof Witch || Enemies.оружие(м.getMainHandItem().getItem()) || Enemies.оружие(м.getOffhandItem().getItem());
    }

    private static boolean оружие(Item что) {
        return что instanceof ProjectileWeaponItem || что instanceof TridentItem;
    }

    static double бьётДо(Mob м) {
        Item в = м.getMainHandItem().getItem();
        if (в instanceof BowItem) {
            return 15.0;
        }
        return в instanceof CrossbowItem ? 8.0 : 10.0;
    }

    public Mob стрелок(BoryaEntity who) {
        Mob ближний = null;
        double ближе = Double.MAX_VALUE;
        for (Mob м : this.злые) {
            double даль;
            if (!м.isAlive() || !Enemies.стрелок(м) || Threat.наКого(м) != who || !this.знает(м) || !this.отозвался(this.нацелилсяС, м) || !м.hasLineOfSight((Entity)who) || (double)м.distanceTo((Entity)who) > Enemies.бьётДо(м) || !((даль = м.distanceToSqr((Entity)who)) < ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public Mob ближний(BoryaEntity who, double радиус) {
        Mob ближний = null;
        double ближе = радиус * радиус;
        for (Mob м : this.злые) {
            double даль;
            if (!м.isAlive() || !this.видит(м) || !((даль = м.distanceToSqr((Entity)who)) <= ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    List<Mob> уНоры(BoryaEntity who, Player ты) {
        ArrayList<Mob> кто = new ArrayList<Mob>();
        for (Mob м : this.злые) {
            if (!м.isAlive() || Threat.наКого(м) != who && (!((double)м.distanceTo((Entity)who) <= 16.0) || !(м.getY() >= who.getY() - 3.0) || !ты.hasLineOfSight((Entity)м))) continue;
            кто.add(м);
        }
        return кто;
    }

    public Mob новый(BoryaEntity who) {
        Mob ближний = null;
        double ближе = Double.MAX_VALUE;
        for (Mob м : this.злые) {
            double даль;
            if (!м.isAlive() || !this.видит(м) || this.заметил.containsKey(м.getUUID()) || !((даль = м.distanceToSqr((Entity)who)) < ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public boolean замечен(Mob м) {
        return this.заметил.containsKey(м.getUUID());
    }

    public void заметил(Mob м) {
        this.заметил.put(м.getUUID(), this.сейчас);
        for (Mob другой : this.злые) {
            if (!this.видит(другой)) continue;
            this.заметил.put(другой.getUUID(), this.сейчас);
        }
    }

    public Mob услышан(BoryaEntity who) {
        Mob ближний = null;
        double ближе = Double.MAX_VALUE;
        for (Mob м : this.злые) {
            double даль;
            UUID кто = м.getUUID();
            Long с = this.слышал.get(кто);
            Long огл = this.оглядывался.get(кто);
            if (!м.isAlive() || с == null || this.сейчас - с > 10L || this.сейчас - с < 2L || this.видит(м) || огл != null && this.сейчас - огл < 200L || !((даль = м.distanceToSqr((Entity)who)) < ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public void оглянулся(Mob м) {
        this.оглядывался.put(м.getUUID(), this.сейчас);
    }

    public Mob слышуНевидного(BoryaEntity who, Predicate<Mob> годится) {
        Mob ближний = null;
        double ближе = Double.MAX_VALUE;
        for (Mob м : this.злые) {
            double даль;
            Long с = this.слышал.get(м.getUUID());
            if (!м.isAlive() || с == null || this.сейчас - с > 10L || this.видит(м) || !годится.test(м) || !((даль = м.distanceToSqr((Entity)who)) < ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public Mob злойРядом(Entity who, double даль) {
        for (Mob м : this.злые) {
            if (!м.isAlive() || м.level() != who.level() || (double)м.distanceTo(who) > даль) continue;
            Long с = this.слышал.get(м.getUUID());
            if (!this.замечен(м) && !this.видит(м) && (с == null || this.сейчас - с > 200L)) continue;
            return м;
        }
        return null;
    }

    public int слышноНевидных() {
        int всего = 0;
        for (Mob м : this.злые) {
            Long с = this.слышал.get(м.getUUID());
            if (!м.isAlive() || с == null || this.сейчас - с > 200L || this.видит(м)) continue;
            ++всего;
        }
        return всего;
    }

    public boolean сторонился(Mob м) {
        Long когда = this.сторонился.get(м.getUUID());
        return когда != null && this.сейчас - когда < 300L;
    }

    public void сторонится(Mob м) {
        this.сторонился.put(м.getUUID(), this.сейчас);
    }

    public long тихо() {
        return this.сейчас - this.последнийРаз;
    }

    public Vec3 стонПосле(long после) {
        return this.стонВ > после ? this.стонГде : null;
    }

    public long стонВ() {
        return this.стонВ;
    }

    public boolean рядом(BoryaEntity who, double радиус) {
        for (Mob м : this.злые) {
            if (!м.isAlive() || !(м.distanceToSqr((Entity)who) < радиус * радиус)) continue;
            return true;
        }
        return false;
    }

    public boolean убилиПоследнего() {
        return this.убит > this.последнийРаз;
    }

    public Mob вДоме(BoryaEntity who, Set<BlockPos> места) {
        for (Mob м : this.злые) {
            if (!м.isAlive() || !места.contains(м.blockPosition()) || !м.hasLineOfSight((Entity)who)) continue;
            return м;
        }
        return null;
    }

    public Mob наТебя(Player ты) {
        Mob ближний = null;
        double ближе = Double.MAX_VALUE;
        for (Mob м : this.злые) {
            double даль;
            if (!м.isAlive() || Threat.наКого(м) != ты || !this.знает(м) || !((даль = м.distanceToSqr((Entity)ты)) < ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    public List<Mob> злые() {
        return Collections.unmodifiableList(this.злые);
    }

    private void присмотр(BoryaEntity who) {
        if (Faint.лежит(who) || Foe.лежит(who) || who.погиб() || who.isSleeping()) {
            return;
        }
        Player ты = who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
        if (ты == null) {
            this.тыДрался = false;
            return;
        }
        int ударДавно = ты.tickCount - ты.getLastHurtMobTimestamp();
        LivingEntity livingEntity = ты.getLastHurtMob();
        if (livingEntity instanceof Mob) {
            Mob битый = (Mob)livingEntity;
            if (ударДавно <= 600) {
                this.тыБил.merge(битый.getUUID(), this.сейчас - (long)ударДавно, Math::max);
            }
        }
        for (Mob м2 : this.злые) {
            if (!м2.isAlive() || Threat.наКого(м2) != ты || !this.знает(м2)) continue;
            UUID кто2 = м2.getUUID();
            if (!this.заТебя.containsKey(кто2)) {
                this.заТебя.put(кто2, this.сейчас);
            }
            if (this.сейчас - this.заТебя.get(кто2) < 4L) continue;
            if ((double)м2.distanceTo((Entity)who) < 8.0 && !(who.tasks().current() instanceof Foe) && this.испугалсяЗаТебя.add(кто2)) {
                who.eyes().выходка(5, 1.0f);
            }
            if (!this.предупредил.containsKey(кто2) && !this.тыБил.containsKey(кто2) && (double)м2.distanceTo((Entity)ты) <= 6.0 && Enemies.сзади(ты, м2) && м2.hasLineOfSight((Entity)ты) && !Fight.бьёт(who, м2)) {
                this.сзадиТебя(who, м2);
                continue;
            }
            this.увиделСзади.remove(кто2);
        }
        LivingEntity бьёшь = ты.getLastHurtMob();
        Mob м2;
        if (бьёшь instanceof Mob && Enemies.злой(м2 = (Mob)бьёшь) && ты.tickCount - ты.getLastHurtMobTimestamp() <= 60 && (double)м2.distanceTo((Entity)who) <= 16.0 && (this.видит(м2) || Sights.видитЧастьСпереди((Entity)who, (Entity)ты))) {
            boolean сам;
            boolean bl = сам = who.дерётсяСейчас() || (Fight.всегда || OpenSkills.бой()) && !who.entityTags().contains("mcfriend.без_драки") && Уверенность.осилит(who, м2);
            if (!сам) {
                Remark.сказать(who, Lines.БОЙ_ДЕРЖИСЬ, null);
            }
            if (!this.тыДрался) {
                McFriend.LOGGER.info("Боря: ты дерёшься рядом — {}", м2.getType().getDescription().getString());
            }
            this.тыДрался = true;
        }
        if (this.тыДрался && !this.злыеУ(ты) && !(who.tasks().current() instanceof Foe)) {
            this.тыДрался = false;
            McFriend.LOGGER.info("Боря: злые у тебя кончились — гляну на тебя");
            who.послеДраки(ты);
        }
    }

    private void сзадиТебя(BoryaEntity who, Mob м) {
        UUID кто = м.getUUID();
        if (Foe.повёрнут(who, м) && Sights.видноЧасть((Entity)who, (Entity)м)) {
            this.увиделСзади.putIfAbsent(кто, this.сейчас);
            if (this.сейчас - this.увиделСзади.get(кто) >= 4L && Remark.сказать(who, Lines.БОЙ_СЗАДИ, null, Enemies.про(м))) {
                this.предупредил.put(кто, this.сейчас);
                this.увиделСзади.remove(кто);
            }
            return;
        }
        this.увиделСзади.remove(кто);
        if (!who.стеречьМожно() || who.дерётсяСейчас()) {
            return;
        }
        Long с = this.обернулсяЗаТебя.get(кто);
        if (с == null) {
            McFriend.LOGGER.info("Боря: злой у тебя за спиной, а я его не вижу — оборачиваюсь ({})", м.getType().getDescription().getString());
            this.обернулсяЗаТебя.put(кто, this.сейчас);
            с = this.сейчас;
        }
        if (this.сейчас - с < 30L) {
            who.eyes().вздрогнуть(м.getEyePosition(), 2);
        }
    }

    public void забытьДраку() {
        this.тыДрался = false;
    }

    boolean злыеУ(Player ты) {
        for (Mob м : this.злые) {
            LivingEntity на;
            if (!м.isAlive() || !this.знает(м) || (на = Threat.наКого(м)) != ты && !(на instanceof BoryaEntity) && !((double)м.distanceTo((Entity)ты) <= 8.0)) continue;
            return true;
        }
        return false;
    }

    static boolean сзади(Player ты, Mob м) {
        Vec3 взгляд = ты.getViewVector(1.0f);
        Vec3 до = м.position().subtract(ты.position());
        double в = Math.hypot(взгляд.x, взгляд.z);
        double д = Math.hypot(до.x, до.z);
        if (в < 1.0E-4 || д < 1.0E-4) {
            return false;
        }
        return (взгляд.x * до.x + взгляд.z * до.z) / (в * д) < Math.cos(Math.toRadians(100.0));
    }

    private void стеречьГлазами(BoryaEntity who) {
        Player ты;
        Entity глазам;
        boolean можно;
        Mob кого = this.стережёт;
        boolean bl = можно = who.стеречьМожно() && !Foe.лежит(who) && !Faint.лежит(who) && !Follow.наХоду(who);
        if (!(кого == null || кого.isAlive() && !кого.isRemoved() && можно)) {
            кого = null;
        }
        this.пауза = false;
        if (кого != null && this.спокойный(who, кого)) {
            if (this.поглядываетНа != кого) {
                this.поглядываетНа = кого;
                this.поглядываетС = this.сейчас;
            }
            this.пауза = (this.сейчас - this.поглядываетС) % 100L >= 20L;
        } else {
            this.поглядываетНа = null;
        }
        глазам = this.пауза ? null : кого;
        if (this.стережёт == null && можно && this.невидноС >= 0L && this.сейчас - this.невидноС >= 40L && (ты = who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive())) != null && Sights.видноЧасть((Entity)who, (Entity)ты)) {
            глазам = ты;
        }
        who.eyes().стеречь((Entity)глазам);
    }

    private boolean спокойный(BoryaEntity who, Mob м) {
        LivingEntity на = Threat.наКого(м);
        if (на instanceof Player || на instanceof BoryaEntity || Enemies.шипит(м)) {
            return false;
        }
        return Foe.сидитДома(who) || !this.подходит(м) && ((double)м.distanceTo((Entity)who) > 10.0 || this.сторонился(м));
    }

    public Mob неспокойный(BoryaEntity who, double радиус) {
        Mob ближний = null;
        double ближе = радиус * радиус;
        for (Mob м : this.злые) {
            double даль;
            if (!м.isAlive() || !this.видит(м) || this.спокойный(who, м) || !((даль = м.distanceToSqr((Entity)who)) <= ближе)) continue;
            ближе = даль;
            ближний = м;
        }
        return ближний;
    }

    private boolean знаетКого(BoryaEntity who) {
        for (Mob м : this.злые) {
            if (!м.isAlive() || м.isRemoved() || м.level() != who.level() || !((double)м.distanceTo((Entity)who) <= 32.0) || !this.знает(м)) continue;
            return true;
        }
        return false;
    }

    public boolean настороже() {
        return this.стережёт != null || this.невидноС >= 0L;
    }

    public String почемуНеСтережёт(BoryaEntity who) {
        Mob ближний = null;
        double ближе = Double.MAX_VALUE;
        for (Mob м : this.злые) {
            if (!м.isAlive() || м.isRemoved() || м.level() != who.level() || !((double)м.distanceTo((Entity)who) < ближе)) continue;
            ближе = м.distanceTo((Entity)who);
            ближний = м;
        }
        if (ближний == null) {
            return "";
        }
        if (this.пауза && this.стережёт != null) {
            return this.стережёт.getName().getString() + ": спокойный — поглядывает";
        }
        String кто = ближний.getName().getString() + ": ";
        String нельзя = who.почемуНеСтеречь();
        if (!нельзя.isEmpty()) {
            return кто + "нельзя — " + нельзя;
        }
        if (Foe.лежит(who) || Faint.лежит(who)) {
            return кто + "нельзя — лежит";
        }
        if (ближний.isInvisible()) {
            return кто + "невидимый";
        }
        if (ближе > 32.0) {
            return кто + "дальше 32";
        }
        if (!this.знает(ближний)) {
            return кто + "не знает — не видел и не слышал 10 с";
        }
        return Sights.видноЧасть((Entity)who, (Entity)ближний) ? кто + "ещё не выбрал" : кто + "не видно";
    }

    private void выбратьКогоСтеречь(BoryaEntity who) {
        Mob лучший = this.стережёт != null && this.годенСтеречь(who, this.стережёт) ? this.стережёт : null;
        double ближе = лучший != null ? (double)лучший.distanceTo((Entity)who) - 3.0 : 32.0;
        for (Mob м : this.злые) {
            double даль;
            if (м == лучший || !this.годенСтеречь(who, м) || !((даль = (double)м.distanceTo((Entity)who)) < ближе)) continue;
            ближе = даль;
            лучший = м;
        }
        this.стережёт = лучший;
        if (лучший != null) {
            this.невидноС = -1L;
        } else if (this.знаетКого(who)) {
            if (this.невидноС < 0L) {
                this.невидноС = this.сейчас;
            }
        } else {
            this.невидноС = -1L;
        }
    }

    private boolean годенСтеречь(BoryaEntity who, Mob м) {
        return м.isAlive() && !м.isRemoved() && !м.isInvisible() && м.level() == who.level() && (double)м.distanceTo((Entity)who) <= 32.0 && this.знает(м) && Sights.видноЧасть((Entity)who, (Entity)м);
    }

    public Mob стережёт() {
        return this.стережёт;
    }

    public void стеречь(Mob м) {
        this.стережёт = м;
    }

    public static interface Голос {
        public long mcfriend$звучал();
    }

    public static interface Цель {
        public boolean mcfriend$наИгрока();

        public TargetingConditions mcfriend$условия();
    }
}

