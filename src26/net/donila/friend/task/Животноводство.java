package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.BranchPerks;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;

/** Боря помогает разводить животных: подкармливает пару из своего мешка. */
public final class Животноводство implements Task {
    static final int RANK = 2;
    private long следующая;
    private int начал;
    private int сделано;

    @Override
    public String name() {
        return "помогает разводить зверей";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel) || who.isSleeping() || who.вОбмороке()) {
            return false;
        }
        if (Level.getGameTime() < this.следующая) {
            return false;
        }
        Player ты = Level.getNearestPlayer((Entity)who, this.дальность());
        if (ты == null || ты.isSpectator()) {
            return false;
        }
        List<Animal> звери = this.рядом((ServerLevel)Level, ты);
        return this.пара(звери) != null && this.еда(who, звери) >= 0;
    }

    private static int уровень() {
        return Math.max(1, SkillTiers.ступень("herd"));
    }

    private static double дальность() {
        return 8.0 + (double)уровень() * 2.0;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.начал = who.tickCount;
        this.сделано = 0;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)who.level();
        Player ты = мир.getNearestPlayer((Entity)who, this.дальность());
        if (ты == null || ты.isSpectator()) {
            return;
        }
        List<Animal> звери = this.рядом(мир, ты);
        // Прокачка «Животноводство»: с 3-й ступени Боря кормит сразу
        // несколько пар за один заход.
        int пар = 1 + Math.max(0, уровень() - 2);
        if (BranchPerks.есть("herd", "golden_carrot")) {
            ++пар;
        }
        boolean накормил = false;
        for (int i = 0; i < пар; ++i) {
            Animal[] пара = this.пара(звери);
            int слот = this.еда(who, звери);
            if (пара == null || слот < 0) {
                break;
            }
            who.bag().removeItem(слот, 1);
            пара[0].setInLove(ты);
            пара[1].setInLove(ты);
            звери.remove(пара[0]);
            звери.remove(пара[1]);
            ++this.сделано;
            накормил = true;
            McFriend.LOGGER.info("Боря: звери — подкормил пару {} в {}", пара[0].getType().getDescriptionId(), ты.blockPosition().toShortString());
        }
        if (!накормил) {
            return;
        }
        if (this.сделано % 2 == 0) {
            BranchPoints.заработать(who, "herd", 1);
        }
        Remark.сказать(who, Lines.ЖИВОТНОВОДСТВО, this);
        long пауза = Math.max(50L, 200L - (long)уровень() * 30L);
        int этап = Math.max(1, SkillTiers.ступень("herd"));
        пауза = (long)((double)пауза * (1.0 - 0.2 * (этап - 1)));
        if (BranchPerks.есть("herd", "enchanted_golden_apple")) {
            пауза = (long)((double)пауза * 0.8);
        }
        this.следующая = мир.getGameTime() + пауза;
    }

    private List<Animal> рядом(ServerLevel мир, Player ты) {
        return new ArrayList<Animal>(мир.getEntitiesOfClass(Animal.class, new AABB(ты.blockPosition()).inflate(this.дальность()), з -> з.isAlive() && !з.isInLove()));
    }

    private Animal[] пара(List<Animal> звери) {
        for (int i = 0; i < звери.size(); ++i) {
            for (int j = i + 1; j < звери.size(); ++j) {
                Animal а = звери.get(i);
                Animal б = звери.get(j);
                if (а.getType() == б.getType() && а.canMate(б)) {
                    return new Animal[]{а, б};
                }
            }
        }
        return null;
    }

    private int еда(BoryaEntity who, List<Animal> звери) {
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack еда = who.bag().getItem(i);
            if (еда.isEmpty()) {
                continue;
            }
            for (Animal з : звери) {
                if (з.isFood(еда)) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    public void end(BoryaEntity who) {
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.сделано >= 1 + уровень() / 2 || who.tickCount - this.начал > 400;
    }
}
