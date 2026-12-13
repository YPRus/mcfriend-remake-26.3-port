/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Получил;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public final class УчитсяКопать
implements Task {
    static final int RANK = 12;
    static final int СМОТРЕТЬ = 15;
    static final int ДОЛЬШЕ = 600;
    private Шаг шаг = Шаг.ДОСТАЁТ;
    private Player ты;
    private int с;
    private boolean кончил;
    private boolean научился;
    private boolean окно;
    private Vec3 рука;
    public static volatile int эффектов;
    private ItemStack былоВЛевой = ItemStack.EMPTY;
    private boolean помнюРуку;

    @Override
    public String name() {
        return "учится копать";
    }

    @Override
    public String doing() {
        return this.шаг == Шаг.ДОСТАЁТ ? "достаёт кирку хозяйки" : "научился копать";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Level Level;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        if (!Кирка.пораУчиться() || !((Level = who.level()) instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        Player ты = Кирка.ты(мир, who, 20.0);
        return Кирка.вместе(мир, who, ты) && ПодЗемлёй.свободен(who) && !who.bubble().говорит() && who.onGround() && !who.isInWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        Player Player;
        this.шаг = Шаг.ДОСТАЁТ;
        this.с = who.tickCount;
        this.кончил = false;
        this.научился = false;
        this.окно = false;
        this.былоВЛевой = ItemStack.EMPTY;
        this.помнюРуку = false;
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            Player = Кирка.ты(мир, who, 28.0);
        } else {
            Player = null;
        }
        this.ты = Player;
        who.stop();
        ItemStack кирка = УчитсяКопать.найтиКирку(who);
        if (!кирка.isEmpty()) {
            Container Container;
            ItemStack вПравой = who.getMainHandItem();
            if (!вПравой.isEmpty() && (Container = who.bag()) instanceof SimpleContainer) {
                SimpleContainer мешок = (SimpleContainer)Container;
                ItemStack не = мешок.addItem(вПравой.copy());
                who.setItemInHand(InteractionHand.MAIN_HAND, не.isEmpty() ? ItemStack.EMPTY : не);
            }
            // Не теряем щит/предмет, который уже был в левой руке.
            this.былоВЛевой = who.getOffhandItem().copy();
            this.помнюРуку = true;
            who.setItemSlot(EquipmentSlot.OFFHAND, кирка.copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0f);
            who.показывать(true);
        }
        this.рука = УчитсяКопать.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
        McFriend.LOGGER.info("Боря: учёба кирке — достаю кирку {}", (кирка.isEmpty() ? "(кирки нет)" : кирка.getHoverName().getString()));
    }

    static ItemStack найтиКирку(BoryaEntity who) {
        ItemStack люба = ItemStack.EMPTY;
        if (КиркаХозяйки.она(who.getMainHandItem())) {
            return who.getMainHandItem();
        }
        if (net.donila.friend.item.ItemKinds.pickaxe(who.getMainHandItem().getItem())) {
            люба = who.getMainHandItem();
        }
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (КиркаХозяйки.она(s)) {
                return s;
            }
            if (!люба.isEmpty() || !net.donila.friend.item.ItemKinds.pickaxe((s.getItem()))) continue;
            люба = s;
        }
        return люба;
    }

    static Vec3 гдеРука(BoryaEntity who) {
        float угол = who.yBodyRot * ((float)Math.PI / 180);
        double вперёд = 0.55;
        double влево = 0.3;
        return new Vec3(who.getX() - (double)Mth.sin((float)угол) * вперёд + (double)Mth.cos((float)угол) * влево, who.getY() + (double)who.getBbHeight() * 0.58, who.getZ() + (double)Mth.cos((float)угол) * вперёд + (double)Mth.sin((float)угол) * влево);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.кончил) {
            return;
        }
        if (who.tickCount - this.с > 600) {
            this.кончил = true;
            return;
        }
        who.eyes().смотреть(this.рука, false);
        if (this.шаг == Шаг.ДОСТАЁТ) {
            if (who.tickCount - this.с >= 15) {
                this.научиться(who);
            }
            return;
        }
        if (!who.bubble().моя(this)) {
            this.открытьОкно(who);
            this.кончил = true;
        }
    }

    private void научиться(BoryaEntity who) {
        Level Level;
        this.шаг = Шаг.ГОВОРИТ;
        if (!Кирка.умеет()) {
            ServerPlayer игрок;
            if (MineProgress.показСтенки() == null || MineProgress.показУзлы() == null) {
                MineProgress.показать(List.of(), List.of("к1"));
            }
            MineProgress.плюсУровень();
            игрок = this.ты instanceof ServerPlayer ? (ServerPlayer)this.ты : null;
            if (игрок != null && ServerPlayNetworking.canSend(игрок, ОкноШахты.TYPE)) {
                MineProgress.ждатьПервоеКопание();
            }
        }
        this.научился = true;
        Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            мир.sendParticles((ParticleOptions)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
        }
        who.показалУровень();
        if (this.ты != null) {
            this.ты.sendOverlayMessage((Component)Component.translatable((String)"mcfriend.mine.level", (Object[])new Object[]{MineProgress.уровень()}));
            net.donila.friend.data.PlayerSound.play(this.ты, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.0f);
            net.donila.friend.data.PlayerSound.play(this.ты, (SoundEvent)SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.8f, 1.0f);
            this.ты.sendSystemMessage((Component)Component.translatable((String)"mcfriend.mine.learned").withStyle(ChatFormatting.GREEN));
        }
        ++эффектов;
        McFriend.LOGGER.info("Боря: учёба кирке — как новый уровень: искры, звук, строка «уровень шахты {}», зелёная надпись", MineProgress.уровень());
        McFriend.LOGGER.info("Боря: учёба кирке — научился копать: «Деревянная кирка» открыта, уровень шахты {}, вместе {} мин, руды {}", new Object[]{MineProgress.уровень(), MineProgress.вместеВШахте() / 1200L, MineProgress.рудыУчёбы()});
        if (!Remark.сказать(who, Lines.ШАХТА_НАУЧИЛСЯ, this)) {
            this.открытьОкно(who);
            this.кончил = true;
        }
    }

    private void открытьОкно(BoryaEntity who) {
        if (this.окно) {
            return;
        }
        this.окно = true;
        who.кирка().окноЖдёт = false;
        УчитсяКопать.послатьОкно(this.ты);
    }

    static void послатьОкно(Player ты) {
        ServerPlayer игрок;
        if (ты instanceof ServerPlayer && ServerPlayNetworking.canSend((ServerPlayer)(игрок = (ServerPlayer)ты), ОкноШахты.TYPE)) {
            ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)new ОкноШахты());
            McFriend.LOGGER.info("Боря: учёба кирке — окно шахты у тебя");
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        who.показывать(false);
        Получил.убратьИзРуки(who);
        if (this.помнюРуку) {
            who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085f);
            this.былоВЛевой = ItemStack.EMPTY;
            this.помнюРуку = false;
        }
        who.инструментДля(Blocks.COAL_ORE.defaultBlockState());
        Gaze.отпустить(who, this.рука);
        if (this.научился && !this.окно) {
            who.кирка().окноЖдёт = true;
        }
        this.ты = null;
        this.рука = null;
    }

    private static enum Шаг {
        ДОСТАЁТ,
        ГОВОРИТ;

    }
}

