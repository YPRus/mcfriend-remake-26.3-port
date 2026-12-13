/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pillar;
import net.donila.friend.task.Task;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Теснота;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

public final class Ягоды
implements Task {
    static final int RANK = 11;
    static final int ЛОЗА_ДАЛЬ = 8;
    static final double ДОТЯНЕТСЯ = 2.6;
    static final int ДОЛЬШЕ = 800;
    static final int ПОТОМ_РАЗ_ИЗ = 3;
    static final int СТОЛБ_ДО = 6;
    static final long НЕ_ДОСТАТЬ_ТИКОВ = 1200L;
    private static final Map<BlockPos, Long> НЕ_ДОСТАТЬ = new HashMap<BlockPos, Long>();
    private Шаг шаг = Шаг.ИДЁТ;
    private BlockPos лоза;
    private Player ты;
    private int с;
    private final Посылка посылка = new Посылка();
    private int trip = -1;
    private boolean впервые;
    private boolean спросил;
    private boolean засвечусь;
    private boolean съел;
    private boolean кончил;
    private Pillar столб;
    private BlockPos низ;
    private int съедено;
    private boolean ест;
    private int наВерху;
    static final int НА_ВЕРХУ = 15;
    static final int ПОДНЯТЬ_ТИКОВ = 160;
    static final double ПОДНЯТЬ_ДАЛЬ = 6.0;
    static final String ХОЧУ = "ягоды";
    private long сбилВ = -1L;
    private long поднимаетС = -1L;
    private boolean ягодаВнизу;
    private ItemStack вМешке = ItemStack.EMPTY;
    private ItemStack костюм = ItemStack.EMPTY;
    private boolean вРуке;
    private int ждал;
    private int пауза;
    private int жевал;
    private int жевать;
    private static final Map<BoryaEntity, long[]> РЯДОМ = new WeakHashMap<BoryaEntity, long[]>();
    private int искалВ = -1073741824;
    private boolean нашёл;

    @Override
    public String name() {
        return "рвёт ягоды";
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "идёт к ягодам";
            case 1 -> "строит столб к ягодам";
            case 2 -> {
                if (this.съел) {
                    yield "съел ягоду";
                }
                yield "рвёт";
            }
            case 3 -> "поднимает ягоду";
            case 4 -> "жуёт ягоду";
            case 5 -> "разбирает столб";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    static boolean впервые(BoryaEntity who) {
        return who.met().встреч(Lines.ШАХТА_ЯГОДЫ_ЧТО) == 0;
    }

    static boolean голоден(BoryaEntity who) {
        double сыт = Поесть.сытость(who);
        return сыт < 5.0 && Поесть.выбрать(who, сыт).isEmpty();
    }

    static boolean голодКЯгодам(BoryaEntity who, ServerLevel мир) {
        if (!Ягоды.голоден(who) || !Теснота.подЗемлёй((Level)мир, who.blockPosition())) {
            return false;
        }
        long[] было = РЯДОМ.get(who);
        if (было != null && (long)who.tickCount - было[0] < 10L && (long)who.tickCount >= было[0]) {
            return было[1] != 0L;
        }
        boolean есть = Ягоды.лоза(мир, who) != null;
        РЯДОМ.put(who, new long[]{who.tickCount, есть ? 1L : 0L});
        return есть;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        boolean попробовать;
        ServerLevel мир;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        Level Level = who.level();
        if (!(Level instanceof ServerLevel && Теснота.подЗемлёй((Level)(мир = (ServerLevel)Level), who.blockPosition()) && ПодЗемлёй.свободен(who))) {
            return false;
        }
        if (Lines.ШАХТА_ПЫШНАЯ.equals(ПодЗемлёй.пещера((Level)мир, who.blockPosition())) && who.met().встреч(Lines.ШАХТА_ПЫШНАЯ) == 0) {
            return false;
        }
        Player ты = ПодЗемлёй.ты(who);
        boolean bl = попробовать = Ягоды.впервые(who) && ты != null && (double)who.distanceTo((Entity)ты) <= 8.0;
        if (!попробовать && !Ягоды.голоден(who)) {
            return false;
        }
        if (who.tickCount - this.искалВ >= 10 || who.tickCount < this.искалВ) {
            this.искалВ = who.tickCount;
            this.нашёл = Ягоды.лоза(мир, who) != null;
        }
        return this.нашёл;
    }

    static BlockPos лоза(ServerLevel мир, BoryaEntity who) {
        long сейчас = мир.getGameTime();
        НЕ_ДОСТАТЬ.values().removeIf(до -> до <= сейчас);
        BlockPos я = who.blockPosition();
        Vec3 глаза = who.getEyePosition();
        BlockPos лучшая = null;
        double ближе = Double.MAX_VALUE;
        for (BlockPos к : BlockPos.betweenClosed((BlockPos)я.offset(-8, -2, -8), (BlockPos)я.offset(8, 9, 8))) {
            Vec3 ягода;
            double даль;
            BlockState что = мир.getBlockState(к);
            if (!(что.getBlock() instanceof CaveVines) || !CaveVines.hasGlowBerries((BlockState)что) || НЕ_ДОСТАТЬ.containsKey(к) || (даль = (ягода = Vec3.atCenterOf((Vec3i)к)).distanceToSqr(глаза)) >= ближе || мир.clip(new ClipContext(глаза, ягода, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)who)).getType() != HitResult.Type.MISS) continue;
            ближе = даль;
            лучшая = к.immutable();
        }
        return лучшая;
    }

    @Override
    public void begin(BoryaEntity who) {
        BlockPos blockPos;
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            blockPos = Ягоды.лоза(мир, who);
        } else {
            blockPos = null;
        }
        this.лоза = blockPos;
        this.ты = ПодЗемлёй.ты(who);
        this.с = who.tickCount;
        this.впервые = Ягоды.впервые(who);
        this.ест = Ягоды.голоден(who);
        this.съедено = 0;
        this.кончил = this.лоза == null;
        this.кЛозе();
        if (this.кончил) {
            this.нашёл = false;
            this.искалВ = who.tickCount;
        }
        if (!this.кончил) {
            who.строить(true);
            who.копатьЗаБлоками(true);
            McFriend.LOGGER.info("Боря: под землёй {} — рву светящиеся ягоды, {}", (this.впервые ? "впервые вижу" : "голоден"), this.лоза.toShortString());
        }
    }

    private void кЛозе() {
        this.шаг = Шаг.ИДЁТ;
        this.посылка.сброс();
        this.trip = -1;
        this.спросил = false;
        this.засвечусь = false;
        this.съел = false;
        this.низ = null;
        this.наВерху = 0;
        this.сбилВ = -1L;
        this.поднимаетС = -1L;
        this.ягодаВнизу = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        BlockPos к;
        Level Level;
        if (this.кончил || !((Level = who.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (who.tickCount - this.с > 800 && this.шаг != Шаг.РАЗБИРАЕТ) {
            this.ест = false;
            if (this.столб != null) {
                this.шаг = Шаг.РАЗБИРАЕТ;
            } else {
                this.кончил = true;
            }
            return;
        }
        if (this.шаг == Шаг.РАЗБИРАЕТ) {
            if (this.столб == null || this.столб.разобрать(who, мир)) {
                this.столб = null;
                if (this.ягодаВнизу) {
                    this.ягодаВнизу = false;
                    this.шаг = Шаг.ПОДБИРАЕТ;
                    this.поднимаетС = мир.getGameTime();
                    return;
                }
                this.дальше(who, мир);
            }
            return;
        }
        if (this.съел) {
            if (!who.bubble().моя(this)) {
                this.слезтьИли(who, мир);
            }
            return;
        }
        if (this.шаг == Шаг.ПОДБИРАЕТ) {
            this.подбирать(who, мир);
            return;
        }
        if (this.шаг == Шаг.ЖУЁТ) {
            this.жевать(who, мир);
            return;
        }
        if (this.впервые && this.ты != null && (double)who.distanceTo((Entity)this.ты) > 8.0 && !who.bubble().моя(this)) {
            McFriend.LOGGER.info("Боря: ягоды впервые — ты в {} бл, бросаю, иду к тебе", String.format(Locale.ROOT, "%.0f", Float.valueOf(who.distanceTo((Entity)this.ты))));
            this.бросить(who, мир);
            return;
        }
        BlockState что = мир.getBlockState(this.лоза);
        if (!(что.getBlock() instanceof CaveVines) || !CaveVines.hasGlowBerries((BlockState)что)) {
            this.слезтьИли(who, мир);
            return;
        }
        Vec3 ягода = Vec3.atCenterOf((Vec3i)this.лоза);
        Gaze.глазами(who, ягода);
        if (who.getEyePosition().distanceTo(ягода) <= 2.6 && (this.шаг != Шаг.СТРОИТ || who.onGround())) {
            this.рвать(who, мир, что);
            return;
        }
        if (this.шаг == Шаг.СТРОИТ) {
            if (this.столб.готов()) {
                this.столб.держать(who);
                if (++this.наВерху > 15) {
                    this.недостать(who, мир, "достроил столб, а не дотянуться");
                }
            } else if (!this.столб.строить(who, мир)) {
                this.недостать(who, мир, "столб не строится");
            }
            return;
        }
        if (!this.посылка.пора(who, ягода, 1.5)) {
            return;
        }
        this.посылка.отметить(who);
        BlockPos blockPos = к = this.низ == null ? this.гдеВстать(мир, who) : null;
        if (к != null && who.WalkTo(к)) {
            this.trip = who.trip();
            this.посылка.послал(who, ягода);
            return;
        }
        if (this.низ == null) {
            this.низ = this.подЛозой(мир, who);
            if (this.низ == null) {
                this.недостать(who, мир, "под лозой встать негде");
                return;
            }
        }
        if (who.blockPosition().equals(this.низ) && who.onGround()) {
            int высота = Mth.ceil((double)((double)this.лоза.getY() + 0.5 - 2.3000000000000003 - (double)((float)this.низ.getY() + who.getEyeHeight())));
            Pillar pillar = this.столб = высота > 6 ? null : Pillar.вверх(who, мир, Math.max(1, высота));
            if (this.столб == null) {
                this.недостать(who, мир, (String)(высота > 6 ? "высоко, столб в " + высота : "столб не поставить"));
                return;
            }
            who.stop();
            this.шаг = Шаг.СТРОИТ;
            McFriend.LOGGER.info("Боря: ягоды высоко — строю столб в {} под лозой, {}", высота, this.низ.toShortString());
            return;
        }
        if (!who.WalkTo(this.низ)) {
            this.недостать(who, мир, "под лозу не дойти");
            return;
        }
        this.trip = who.trip();
        this.посылка.послал(who, ягода);
    }

    private void рвать(BoryaEntity who, ServerLevel мир, BlockState что) {
        if (this.шаг != Шаг.СТРОИТ || this.столб == null) {
            who.stop();
        } else {
            this.столб.держать(who);
        }
        if (!this.спросил) {
            this.спросил = true;
            if (Ягоды.впервые(who)) {
                Set<String> метки;
                this.засвечусь = who.getRandom().nextInt(6) == 0;
                Set<String> set = метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
                if (Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_ЧТО, this, метки, метки)) {
                    return;
                }
                this.засвечусь = false;
            }
        }
        if (who.bubble().моя(this)) {
            return;
        }
        this.сбить(мир, who, что);
    }

    private void слезтьИли(BoryaEntity who, ServerLevel мир) {
        if (this.столб != null) {
            this.шаг = Шаг.РАЗБИРАЕТ;
            return;
        }
        this.дальше(who, мир);
    }

    private void дальше(BoryaEntity who, ServerLevel мир) {
        BlockPos следующая;
        double сыт = Поесть.сытость(who);
        boolean ещё = this.ест && сыт < 7.0 && Поесть.выбрать(who, сыт).isEmpty() && who.tickCount - this.с < 800;
        BlockPos blockPos = следующая = ещё ? Ягоды.лоза(мир, who) : null;
        if (следующая == null) {
            this.кончил = true;
            return;
        }
        this.лоза = следующая;
        this.впервые = false;
        this.кЛозе();
    }

    private void бросить(BoryaEntity who, ServerLevel мир) {
        this.впервые = false;
        this.ест = false;
        if (this.столб != null) {
            this.шаг = Шаг.РАЗБИРАЕТ;
            return;
        }
        this.кончил = true;
    }

    private void недостать(BoryaEntity who, ServerLevel мир, String почему) {
        НЕ_ДОСТАТЬ.put(this.лоза, мир.getGameTime() + 1200L);
        McFriend.LOGGER.info("Боря: до ягод в {} не достать — {}", this.лоза.toShortString(), почему);
        if (this.столб != null && !this.столб.блоки.isEmpty()) {
            this.шаг = Шаг.РАЗБИРАЕТ;
            return;
        }
        this.столб = null;
        this.дальше(who, мир);
    }

    private BlockPos гдеВстать(ServerLevel мир, BoryaEntity who) {
        BlockPos лучшая = null;
        for (BlockPos к : BlockPos.betweenClosed((BlockPos)this.лоза.offset(-2, -4, -2), (BlockPos)this.лоза.offset(2, 0, 2))) {
            if (!Terrain.standable((BlockGetter)мир, к, who.getBbHeight()) || Vec3.atBottomCenterOf((Vec3i)к).add(0.0, (double)who.getEyeHeight(), 0.0).distanceTo(Vec3.atCenterOf((Vec3i)this.лоза)) > 2.4 || лучшая != null && !(к.distSqr((Vec3i)who.blockPosition()) < лучшая.distSqr((Vec3i)who.blockPosition()))) continue;
            лучшая = к.immutable();
        }
        return лучшая;
    }

    private BlockPos подЛозой(ServerLevel мир, BoryaEntity who) {
        for (int dy = 1; dy <= 12; ++dy) {
            BlockPos к = this.лоза.below(dy);
            if (Terrain.standable((BlockGetter)мир, к, who.getBbHeight())) {
                return к.immutable();
            }
            if (мир.getBlockState(к).getCollisionShape((BlockGetter)мир, к).isEmpty()) continue;
            return null;
        }
        return null;
    }

    private void сбить(ServerLevel мир, BoryaEntity who, BlockState что) {
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        CaveVines.use((Entity)who, (BlockState)что, (Level)мир, (BlockPos)this.лоза);
        this.поднимаетС = this.сбилВ = мир.getGameTime();
        this.ягодаВнизу = false;
        this.шаг = Шаг.ПОДБИРАЕТ;
        Vec3 откуда = Vec3.atCenterOf((Vec3i)this.лоза);
        who.хочу(ХОЧУ, лежит -> (лежит.getItem().getItem() == Items.GLOW_BERRIES) && лежит.position().distanceTo(откуда) <= 6.0, this.сбилВ + 800L);
        McFriend.LOGGER.info("Боря: сбил светящуюся ягоду с лозы {} — подниму и съем", this.лоза.toShortString());
    }

    private ItemEntity упавшая(ServerLevel мир, BoryaEntity who) {
        Vec3 откуда = Vec3.atCenterOf((Vec3i)this.лоза);
        ItemEntity лучшая = null;
        for (ItemEntity лежит : мир.getEntitiesOfClass(ItemEntity.class, new AABB(this.лоза).inflate(6.0), л -> л.isAlive() && (л.getItem().getItem() == Items.GLOW_BERRIES) && л.position().distanceTo(откуда) <= 6.0)) {
            if (лучшая != null && !(лежит.distanceToSqr((Entity)who) < лучшая.distanceToSqr((Entity)who))) continue;
            лучшая = лежит;
        }
        return лучшая;
    }

    private void подбирать(BoryaEntity who, ServerLevel мир) {
        BoryaEntity.Подобрал п;
        if (this.столб != null) {
            this.столб.держать(who);
        }
        if ((п = who.подобрал()) != null && (п.что().getItem() == Items.GLOW_BERRIES) && п.когда() >= this.сбилВ) {
            who.неХочу(ХОЧУ);
            this.начатьЖевать(who, мир);
            return;
        }
        ItemEntity лежит = this.упавшая(мир, who);
        long ждёт = мир.getGameTime() - this.поднимаетС;
        if (лежит == null && ждёт > 20L || ждёт > 160L) {
            who.неХочу(ХОЧУ);
            McFriend.LOGGER.info("Боря: сбитую ягоду не поднял — {}", лежит == null ? "её нет" : "не достать, в " + лежит.blockPosition().toShortString());
            this.слезтьИли(who, мир);
            return;
        }
        if (лежит == null) {
            return;
        }
        Gaze.глазами(who, (Entity)лежит);
        if (!лежит.onGround()) {
            return;
        }
        if (this.столб != null) {
            if (лежит.getY() < who.getY() - 0.6) {
                McFriend.LOGGER.info("Боря: ягода упала мимо столба — слезаю за ней");
                this.ягодаВнизу = true;
                this.шаг = Шаг.РАЗБИРАЕТ;
            }
            return;
        }
        if ((double)who.distanceTo((Entity)лежит) > 1.2 && this.посылка.пора(who, лежит.position(), 1.5)) {
            this.посылка.отметить(who);
            if (who.WalkTo(лежит.blockPosition())) {
                this.trip = who.trip();
                this.посылка.послал(who, лежит.position());
            }
        }
    }

    private void начатьЖевать(BoryaEntity who, ServerLevel мир) {
        ItemStack неВлезло;
        this.вМешке = ItemStack.EMPTY;
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            if (!(мешок.getItem(i).getItem() == Items.GLOW_BERRIES)) continue;
            this.вМешке = мешок.getItem(i);
            break;
        }
        if (this.вМешке.isEmpty()) {
            McFriend.LOGGER.info("Боря: поднятой ягоды в мешке нет — без неё");
            this.слезтьИли(who, мир);
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        this.шаг = Шаг.ЖУЁТ;
        this.вРуке = false;
        this.костюм = ItemStack.EMPTY;
        ItemStack держал = who.getMainHandItem();
        ItemStack itemStack = неВлезло = держал.isEmpty() ? ItemStack.EMPTY : who.stow(держал);
        if (неВлезло.isEmpty()) {
            this.костюм = this.вМешке.copyWithCount(1);
            who.setItemInHand(InteractionHand.MAIN_HAND, this.костюм);
            who.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
            this.вРуке = true;
        } else {
            who.setItemInHand(InteractionHand.MAIN_HAND, неВлезло);
        }
        this.пауза = Settings.get().eatPause();
        this.ждал = 0;
        this.жевал = 0;
        this.жевать = Math.max(1, Food.chewTicks(this.вМешке) - 1);
        McFriend.LOGGER.info("Боря: поднял светящуюся ягоду — жую");
    }

    private void жевать(BoryaEntity who, ServerLevel мир) {
        boolean послеВопроса;
        if (this.столб != null) {
            this.столб.держать(who);
        }
        if (this.ждал < this.пауза) {
            ++this.ждал;
            if (this.ждал == this.пауза && this.вРуке) {
                who.startUsingItem(InteractionHand.MAIN_HAND);
            }
            return;
        }
        if (++this.жевал < this.жевать) {
            return;
        }
        if (this.вРуке && !who.isUsingItem()) {
            this.снятьКостюм(who);
            this.съел = true;
            this.шаг = Шаг.РВЁТ;
            return;
        }
        if (this.вРуке) {
            who.stopUsingItem();
        }
        double даёт = Food.eat(who.bag(), this.вМешке);
        Meter сытость = who.meters().get("сытость");
        if (сытость != null) {
            сытость.add(даёт);
        }
        who.отметитьЕду();
        who.усталость().поел(who);
        мир.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 0.4f, 1.0f);
        this.снятьКостюм(who);
        this.съел = true;
        ++this.съедено;
        this.шаг = Шаг.РВЁТ;
        McFriend.LOGGER.info("Боря: съел светящуюся ягоду — сытости прибыло {}, стало {}", String.format(Locale.ROOT, "%.1f", даёт), String.format(Locale.ROOT, "%.1f", Поесть.сытость(who)));
        boolean bl = послеВопроса = who.met().встреч(Lines.ШАХТА_ЯГОДЫ_СЪЕЛ) == 0 || this.засвечусь;
        if (послеВопроса || who.getRandom().nextInt(3) == 0) {
            Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
            Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_СЪЕЛ, this, метки, метки);
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || who.tickCount - this.с > 800 && this.столб == null;
    }

    private void снятьКостюм(BoryaEntity who) {
        this.вМешке = ItemStack.EMPTY;
        if (!this.вРуке) {
            return;
        }
        this.вРуке = false;
        if (who.isUsingItem()) {
            who.stopUsingItem();
        }
        if (who.getMainHandItem() == this.костюм) {
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.MAINHAND, 2.0f);
        } else {
            Container мешок = who.bag();
            for (int i = 0; i < мешок.getContainerSize(); ++i) {
                if (мешок.getItem(i) != this.костюм) continue;
                мешок.setItem(i, ItemStack.EMPTY);
                break;
            }
        }
        this.костюм = ItemStack.EMPTY;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.неХочу(ХОЧУ);
        this.снятьКостюм(who);
        who.строить(false);
        who.копатьЗаБлоками(false);
        if (this.лоза != null) {
            Gaze.отпустить(who, Vec3.atCenterOf((Vec3i)this.лоза));
        }
        this.лоза = null;
        this.ты = null;
        this.trip = -1;
        this.столб = null;
        this.низ = null;
    }

    private static enum Шаг {
        ИДЁТ,
        СТРОИТ,
        РВЁТ,
        ПОДБИРАЕТ,
        ЖУЁТ,
        РАЗБИРАЕТ;

    }
}

