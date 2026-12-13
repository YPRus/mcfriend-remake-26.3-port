package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Навык «Ночной дозор»: Боря ходит кругами у дома и следит за злыми. */
public final class Дозор implements Task {
    static final int RANK = 2;
    private BlockPos центр;
    private int шаг;
    private int конец;
    private boolean тревога;

    @Override
    public String name() {
        return "стоит на страже";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!BoryaSkills.есть(BoryaSkills.ДОЗОР) || !who.уДома() || who.isSleeping() || who.вОбмороке()) {
            return false;
        }
        Level Level = who.level();
        if (!(Level instanceof ServerLevel) || !net.donila.friend.data.WeatherSupport.isNight(Level)) {
            return false;
        }
        Task дело = who.tasks().current();
        return !(дело instanceof Fight || дело instanceof Foe || дело instanceof Sleep || дело instanceof Faint);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.центр = who.blockPosition();
        this.шаг = 0;
        this.конец = who.tickCount + 2400;
        this.тревога = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerLevel мир = (ServerLevel)who.level();
        boolean злойРядом = !мир.getEntitiesOfClass(Mob.class,
            who.getBoundingBox().inflate(12.0), м -> м.isAlive() && Enemies.злой(м)).isEmpty();
        if (злойРядом && !this.тревога) {
            this.тревога = Remark.сказать(who, Lines.ДОЗОР, this);
        }
        if (who.tickCount % 80 != 0) {
            return;
        }
        double угол = (double)this.шаг * 0.9;
        int x = this.центр.getX() + (int)Math.round(Math.cos(угол) * 6.0);
        int z = this.центр.getZ() + (int)Math.round(Math.sin(угол) * 6.0);
        who.WalkTo(new BlockPos(x, this.центр.getY(), z));
        ++this.шаг;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.tickCount >= this.конец || !net.donila.friend.data.WeatherSupport.isNight(who.level()) || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        McFriend.LOGGER.info("Боря: закончил дозор, тревога {}", this.тревога);
    }
}
