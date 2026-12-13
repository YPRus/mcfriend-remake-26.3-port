package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Навык «Рыбалка»: Боря ловит рыбу рядом с водой и несёт её игроку. */
public final class Рыбалка implements Task {
    static final int RANK = 2;
    private BlockPos вода;
    private int конец;
    private int поймал;
    private boolean сказал;

    @Override
    public String name() {
        return "ловит рыбу";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!BoryaSkills.есть(BoryaSkills.РЫБАЛКА) || who.isSleeping() || who.вОбмороке() || who.ordered()) {
            return false;
        }
        // Без удочки рыбу не ловим: раньше Боря «доставал» её из воздуха,
        // даже когда игрок просто разлил ведро воды.
        if (!Рыбалка.естьУдочка(who)) {
            return false;
        }
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return false;
        }
        Player ты = Рыбалка.свой(who, 12.0);
        BlockPos центр = ты != null ? ты.blockPosition() : who.blockPosition();
        if (ты == null && !who.уДома() && !who.рыбачитьПросили()) {
            return false;
        }
        return this.найтиВоду((ServerLevel)Level, центр) != null;
    }

    /** Ближайший игрок, но только свой: чужому рыбу не отдаём. */
    private static Player свой(BoryaEntity who, double радиус) {
        Player ты = who.level().getNearestPlayer((Entity)who, радиус);
        return ты != null && !ты.isSpectator() && ты.isAlive() && who.мой(ты) ? ты : null;
    }

    private BlockPos найтиВоду(ServerLevel мир, BlockPos центр) {
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        // Ищем воду не только на уровне ног: пруд может быть на берегу выше
        // или ниже, а раньше такой Боря не видел и «ловил» без воды.
        for (int dy = -3; dy <= 2; ++dy) {
            for (int dx = -8; dx <= 8; ++dx) {
                for (int dz = -8; dz <= 8; ++dz) {
                    к.set(центр.getX() + dx, центр.getY() + dy, центр.getZ() + dz);
                    if (мир.getFluidState((BlockPos)к).is(FluidTags.WATER)) {
                        return к.immutable();
                    }
                }
            }
        }
        return null;
    }

    private static boolean естьУдочка(BoryaEntity who) {
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack стек = who.bag().getItem(i);
            if (!стек.isEmpty() && (стек.getItem() == Items.FISHING_ROD)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerLevel мир = (ServerLevel)who.level();
        Player ты = Рыбалка.свой(who, 12.0);
        this.вода = this.найтиВоду(мир, ты != null ? ты.blockPosition() : who.blockPosition());
        this.конец = who.tickCount + 1000;
        this.поймал = 0;
        this.сказал = false;
        if (this.вода != null) {
            who.WalkTo(this.вода);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.сказал) {
            this.сказал = Remark.сказать(who, Lines.РЫБАЛКА, this);
        }
        if (this.вода == null || who.tickCount % 120 != 0) {
            return;
        }
        Player ты = Рыбалка.свой(who, 12.0);
        if (ты != null) {
            // Готовую рыбу отдаём сразу; сырую сперва жарит задача «Готовит».
            ItemStack готовое = Рыбалка.взятьГотовое(who);
            if (!готовое.isEmpty()) {
                Toss.подНоги(who, готовое, ты.getEyePosition());
                return;
            }
        }
        if (who.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(this.вода)) > 16.0) {
            who.WalkTo(this.вода);
            return;
        }
        int сколько = net.donila.friend.skills.BoryaSkills.есть(net.donila.friend.skills.BoryaSkills.УЛОВ) ? 2 : 1;
        ItemStack рыба = new ItemStack((net.minecraft.world.level.ItemLike)(who.getRandom().nextBoolean() ? Items.COD : Items.SALMON), сколько);
        ItemStack остаток = who.stow(рыба);
        if (!остаток.isEmpty()) {
            McFriend.LOGGER.info("Боря: поймал рыбу, но мешок полон — улов пропал");
        }
        ++this.поймал;
        McFriend.LOGGER.info("Боря: поймал рыбу — {}", рыба.getHoverName().getString());
    }

    private static ItemStack взятьГотовое(BoryaEntity who) {
        ItemStack взял = Toss.take(who.bag(), new ItemStack((net.minecraft.world.level.ItemLike)Items.COOKED_COD), 1);
        if (!взял.isEmpty()) {
            return взял;
        }
        return Toss.take(who.bag(), new ItemStack((net.minecraft.world.level.ItemLike)Items.COOKED_SALMON), 1);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.tickCount >= this.конец || this.поймал >= 4 || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
    }
}
