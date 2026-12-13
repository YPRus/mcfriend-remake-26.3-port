/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Посылка;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public final class ПослеСна
implements Task {
    static final int RANK = 12;
    static final double БЛИЖЕ = 3.0;
    static final int ПЕШКОМ = 300;
    static final long ЖИВЁТ = 2400L;
    static final double ЗА_СПИНОЙ = 6.0;
    private Player ты;
    private int с;
    private final Посылка посылка = new Посылка();
    private int trip = -1;
    private boolean кончил;
    private boolean вРуке;
    private ItemStack былоВЛевой = ItemStack.EMPTY;
    private boolean помнюРуку;

    @Override
    public String name() {
        return "после сна в шахте";
    }

    @Override
    public String doing() {
        return "несёт тебе кровать";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        boolean проснулся;
        Level Level;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        if (who.isSleeping() || who.вОбмороке() || !((Level = who.level()) instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        Кирка к = who.кирка();
        boolean bl = проснулся = к.проснулсяВ >= 0L && мир.getGameTime() - к.проснулсяВ <= 2400L;
        if (!проснулся && к.проснулсяВ >= 0L) {
            к.проснулсяВ = -1L;
        }
        return (к.несётКровать && ПослеСна.естьКровать(who) || проснулся) && Кирка.ты(мир, who, 512.0) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = false;
        this.с = who.tickCount;
        this.посылка.сброс();
        this.trip = -1;
        this.вРуке = false;
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            this.кончил = true;
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        Кирка к = who.кирка();
        this.ты = Кирка.ты(мир, who, 512.0);
        if (!к.несётКровать) {
            к.проснулсяВ = -1L;
            if (к.тыБылТут || this.ты == null) {
                if (this.ты != null) {
                    Remark.сказать(who, Lines.СОН_ТЫ_ТУТ, null);
                }
                McFriend.LOGGER.info("Боря: сон в шахте — проснулся, ты рядом: кровать оставил");
                this.кончил = true;
                return;
            }
            if (!this.снять(who, мир, к.кроватьПослеСна)) {
                McFriend.LOGGER.info("Боря: сон в шахте — проснулся, тебя нет, а кровати уже нет: иду к тебе");
                this.кончил = true;
                return;
            }
            к.несётКровать = true;
        }
        this.показать(who);
        McFriend.LOGGER.info("Боря: сон в шахте — несу тебе кровать, ты в {} бл", String.format(Locale.ROOT, "%.0f", Float.valueOf(who.distanceTo((Entity)this.ты))));
        if ((double)who.distanceTo((Entity)this.ты) > 60.0) {
            this.перенестись(who);
        }
    }

    static boolean естьКровать(BoryaEntity who) {
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (!(net.donila.friend.item.ItemKinds.bed(who.bag().getItem(i).getItem()))) continue;
            return true;
        }
        return false;
    }

    static BlockPos изголовье(BlockPos где, BlockState s) {
        return s.getValue((Property)BedBlock.PART) == BedPart.HEAD ? где.immutable() : где.relative((Direction)s.getValue((Property)BedBlock.FACING)).immutable();
    }

    private boolean снять(BoryaEntity who, ServerLevel мир, BlockPos где) {
        SimpleContainer мешок;
        if (где == null || !(мир.getBlockState(где).getBlock() instanceof BedBlock)) {
            return false;
        }
        BlockState s = мир.getBlockState(где);
        BlockPos голова = ПослеСна.изголовье(где, s);
        BlockState г = мир.getBlockState(голова);
        if (!(г.getBlock() instanceof BedBlock) || голова.equals(who.кровать().где())) {
            return false;
        }
        ItemStack кровать = new ItemStack((ItemLike)г.getBlock());
        Container Container = who.bag();
        if (!(Container instanceof SimpleContainer) || !(мешок = (SimpleContainer)Container).canAddItem(кровать)) {
            return false;
        }
        BlockPos ноги = голова.relative(((Direction)г.getValue((Property)BedBlock.FACING)).getOpposite());
        BlockState н = мир.getBlockState(ноги);
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        мир.destroyBlock(голова, false, (Entity)who, 512);
        if (н.getBlock() instanceof BedBlock) {
            мир.levelEvent(2001, ноги, Block.getId((BlockState)н));
            if (мир.getBlockState(ноги).getBlock() instanceof BedBlock) {
                мир.removeBlock(ноги, false);
            }
        }
        мешок.addItem(кровать);
        McFriend.LOGGER.info("Боря: сон в шахте — снял кровать {}, несу тебе", голова.toShortString());
        return true;
    }

    private void показать(BoryaEntity who) {
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!(net.donila.friend.item.ItemKinds.bed(s.getItem()))) continue;
            if (!this.помнюРуку) {
                this.былоВЛевой = who.getOffhandItem().copy();
                this.помнюРуку = true;
            }
            who.setItemSlot(EquipmentSlot.OFFHAND, s.copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
            this.вРуке = true;
            return;
        }
    }

    private void убрать(BoryaEntity who) {
        if (this.вРуке && net.donila.friend.item.ItemKinds.bed(who.getOffhandItem().getItem())) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
        this.вРуке = false;
        if (this.помнюРуку) {
            who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
            this.былоВЛевой = ItemStack.EMPTY;
            this.помнюРуку = false;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.кончил || this.ты == null) {
            return;
        }
        if (!this.ты.isAlive()) {
            this.кончил = true;
            return;
        }
        if ((double)who.distanceTo((Entity)this.ты) <= 3.0) {
            who.stop();
            Gaze.at((Mob)who, this.ты.getEyePosition());
            Remark.сказать(who, Lines.СОН_ТЫ_НЕДАЛЕКО, null);
            this.кинуть(who);
            return;
        }
        if ((who.tickCount - this.с > 300 || (double)who.distanceTo((Entity)this.ты) > 60.0) && this.перенестись(who)) {
            return;
        }
        if (this.посылка.пора(who, this.ты.position(), 2.0)) {
            BlockPos к = Spots.near((BlockGetter)who.level(), Spots.of(who.level()), this.ты.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight());
            this.посылка.кТебе(who, к != null ? к : this.ты.blockPosition(), this.ты.position(), 2.0);
            this.trip = who.trip();
        }
    }

    private boolean перенестись(BoryaEntity who) {
        if (!Teleport.заСпину(who, this.ты, 6.0) && !Teleport.поближе(who, this.ты)) {
            return false;
        }
        Gaze.at((Mob)who, this.ты.getEyePosition());
        Remark.сказать(who, Lines.СОН_ОДИН_ДАЛЕКО, null);
        this.кинуть(who);
        McFriend.LOGGER.info("Боря: сон в шахте — проснулся один, ты далеко: перенёсся к тебе с кроватью");
        return true;
    }

    private void кинуть(BoryaEntity who) {
        this.убрать(who);
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!(net.donila.friend.item.ItemKinds.bed(s.getItem()))) continue;
            ItemStack одна = s.split(1);
            who.bag().setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
            ItemEntity лежит = Toss.подНоги((LivingEntity)who, одна, this.ты.position());
            McFriend.LOGGER.info("Боря: сон в шахте — кинул тебе кровать {}", (лежит == null ? "(не вышло)" : лежит.blockPosition().toShortString()));
            break;
        }
        who.кирка().несётКровать = false;
        this.кончил = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.убрать(who);
        Gaze.отпустить(who, this.ты != null ? this.ты.getEyePosition() : null);
        this.ты = null;
        this.trip = -1;
    }
}

