package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/**
 * Повадки при высокой скуке: ходит кругами, задумывается (и перестаёт
 * замечать блоки) или спотыкается. Скука падает после каждого «развлечения».
 */
public final class Скука extends NothingToDo {
    static final int RANK = 1;
    private static final int КРУГИ = 0;
    private static final int ЗАДУМАЛСЯ = 1;
    private static final int СПОТКНУЛСЯ = 2;
    private int шаг;
    private int конец;
    private int повтор;
    private long кругЦентр;
    private boolean сказал;

    @Override
    public String name() {
        return switch (this.шаг) {
            case ЗАДУМАЛСЯ -> "задумался";
            case СПОТКНУЛСЯ -> "споткнулся";
            default -> "ходит кругами";
        };
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.скука() < 60.0f || who.isSleeping() || who.вОбмороке() || who.ordered() || who.fleeing()) {
            return false;
        }
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return false;
        }
        Player ты = Level.getNearestPlayer((Entity)who, 14.0);
        return ты != null && !ты.isSpectator() && who.tasks().безДела();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.шаг = who.getRandom().nextInt(3);
        this.конец = who.tickCount + 240;
        this.повтор = 0;
        this.сказал = false;
        this.кругЦентр = who.blockPosition().asLong();
        if (this.шаг == КРУГИ) {
            this.идтиПоКругу(who);
        } else if (this.шаг == ЗАДУМАЛСЯ) {
            who.stop();
            who.задуматься(180);
            // Задумавшись, Боря не копает и не строит — «не замечает» блоков.
            who.пешком(true);
            who.безЛопаты(true);
            who.строить(false);
            who.eyes().глядетьГоловой(who.getEyePosition().add(0.0, -6.0, 0.0), 180);
        } else {
            Vec3 вверх = who.getEyePosition().add(0.0, 3.0, 0.0);
            who.eyes().вздрогнуть(вверх, 20);
            who.setDeltaMovement(who.getDeltaMovement().scale(0.25));
            who.скукуСбросить(35.0f);
            this.конец = who.tickCount + 60;
        }
    }

    private void идтиПоКругу(BoryaEntity who) {
        double угол = (double)this.повтор * 0.9;
        int x = who.blockPosition().getX() + (int)Math.round(Math.cos(угол) * 3.0);
        int z = who.blockPosition().getZ() + (int)Math.round(Math.sin(угол) * 3.0);
        who.WalkTo(new BlockPos(x, who.blockPosition().getY(), z));
        ++this.повтор;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.сказал && who.tickCount % 20 == 0) {
            this.сказал = Remark.сказать(who, Lines.СКУКА, this);
        }
        if (this.шаг == КРУГИ && who.tickCount % 30 == 0) {
            this.идтиПоКругу(who);
        } else if (this.шаг == ЗАДУМАЛСЯ && who.tickCount % 60 == 0) {
            who.eyes().глядетьГоловой(who.getEyePosition().add(0.0, -6.0, 0.0), 120);
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.tickCount >= this.конец || who.скука() < 25.0f || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        who.пешком(false);
        who.безЛопаты(false);
        who.строить(true);
        who.eyes().отпустить();
        who.скукуСбросить(this.шаг == ЗАДУМАЛСЯ ? 15.0f : 30.0f);
        McFriend.LOGGER.info("Боря: скука — {} (уровень {})", this.name(), who.скука());
    }
}
