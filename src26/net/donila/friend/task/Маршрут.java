package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

/**
 * Долгий переход к игроку: Боря строит маршрут через Router и идёт по
 * промежуточным точкам. Поиск больше не считается одним куском в тике —
 * он размазан по кадрам по 2 мс, иначе на длинных путях падал TPS.
 */
public final class Маршрут implements Task {
    static final int RANK = 12;
    private static final double БЮДЖЕТ_МС = 2.0;
    private static final int ПЕРЕСЧЁТ_ТИКОВ = 600;
    private static final int ПРЕДЕЛ_УЗЛОВ = 4000;
    private static final int СДВИГ_ЦЕЛИ = 24;

    private Route путь = Route.NONE;
    private Router.Search поиск;
    private BlockPos цельПоиска;
    private BlockPos цель;
    private int trip = -1;
    private long идтиДо = -1L;
    private int пересчёт;
    private int конец;
    private int безДороги;

    @Override
    public String name() {
        return "строит маршрут";
    }

    @Override
    public int rank() {
        return RANK;
    }

    private static Player хозяин(BoryaEntity who) {
        if (who.хозяин() == null) {
            return null;
        }
        return who.level().getPlayerByUUID(who.хозяин());
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.isSleeping() || who.вОбмороке() || who.ordered() || !(who.level() instanceof ServerLevel)) {
            return false;
        }
        Task дело = who.tasks().current();
        if (дело instanceof Fight || дело instanceof Foe || дело instanceof Faint || дело instanceof Fallen || дело instanceof Sleep) {
            return false;
        }
        // Долгий переход — только запасной вариант, когда Боря без дела.
        // Раньше «строит маршрут» (ранг 12) перебивал рубку и шахту (ранг 2):
        // он бросал дерево, шёл к игроку, у 20 блоков разворачивался обратно
        // и так по кругу. Игроки видели «ступор» на 10–40 блоках и то, что
        // добытое так и не доходит до них (issue #5, #10, #12).
        if (дело != null
                && !(дело instanceof NothingToDo)
                && !(дело instanceof Follow)
                && !(дело instanceof HomeIdle)
                && !(дело instanceof УВхода)
                && !(дело instanceof Блоки)) {
            return false;
        }
        Player хозяин = Маршрут.хозяин(who);
        // Долгий маршрут — только для по-настоящему дальней дистанции.
        // Раньше порог был 32 блока, и на 30–40 блоках Боря вставал и
        // «строил маршрут» вместо обычного шага: игрок видел его в 10–20
        // блоках и думал, что тот завис (issue #5, zzz321123-dev).
        return хозяин != null && !хозяин.isSpectator() && хозяин.distanceToSqr(who) > 2304.0;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.пересчёт = 0;
        this.конец = who.tickCount + 2400;
        this.путь = Route.NONE;
        this.поиск = null;
        this.цельПоиска = null;
        this.цель = null;
        this.trip = -1;
        this.идтиДо = -1L;
        this.безДороги = 0;
        // Долгий переход к игроку — не повод строить мост из блоков:
        // разрешаем Боре плыть, иначе на воде он застревал.
        who.вплавь(true);
    }

    private void начатьПоиск(BoryaEntity who, Player хозяин) {
        this.поиск = Router.begin(who.level(), who.blockPosition(), хозяин.blockPosition(), who.body())
            .cap(ПРЕДЕЛ_УЗЛОВ);
        this.цельПоиска = хозяин.blockPosition().immutable();
        this.пересчёт = who.tickCount + ПЕРЕСЧЁТ_ТИКОВ;
    }

    /** Один шаг поиска за тик — не больше БЮДЖЕТ_МС, чтобы не жечь TPS. */
    private void шагПоиска(BoryaEntity who) {
        if (this.поиск == null) {
            return;
        }
        this.поиск.think(БЮДЖЕТ_МС);
        if (!this.поиск.done()) {
            return;
        }
        this.путь = this.поиск.visited() > 0 ? this.поиск.route() : Route.NONE;
        // Без дороги пробуем снова скоро (а не через полминуты): игрок мог
        // уйти в место, куда пути пока нет.
        this.пересчёт = who.tickCount + (this.путь.isEmpty() ? 100 : ПЕРЕСЧЁТ_ТИКОВ);
        McFriend.LOGGER.info("Боря: маршрут к тебе — {} шагов, {}", this.путь.size(),
            this.путь.reached() ? "дошёл" : "ищу обход");
        this.поиск = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        this.шагПоиска(who);
        Player хозяин = Маршрут.хозяин(who);
        if (хозяин == null) {
            return;
        }
        // Пока идём к тебе, вода — не препятствие: плывём, а не строим мост.
        who.вплавь(true);
        who.вплавьДо(who.level().getGameTime() + 40L);
        if (this.поиск == null && this.путь.isEmpty()) {
            if (this.безДороги == 0) {
                this.безДороги = who.tickCount;
            } else if (who.tickCount - this.безДороги > 600
                    && who.distanceToSqr(хозяин) > 256.0
                    && Teleport.кТебеНетДороги(who, хозяин, "маршрута нет")) {
                this.безДороги = 0;
                return;
            }
        } else {
            this.безДороги = 0;
        }
        if (this.поиск == null && who.tickCount >= this.пересчёт
                && (this.цельПоиска == null || this.цельПоиска.distSqr(хозяин.blockPosition()) > (double)(СДВИГ_ЦЕЛИ * СДВИГ_ЦЕЛИ))) {
            this.начатьПоиск(who, хозяин);
        }
        List<BlockPos> точки = this.путь.positions();
        BlockPos новаяЦель = точки.isEmpty()
            ? хозяин.blockPosition()
            : точки.get(Math.min(3, точки.size() - 1));
        // sendTo() каждый раз пересчитывает путь целиком — зовём его только
        // когда цель реально сменилась, дорога сбросилась или прошёл таймаут.
        // «Реально» — это на 3+ блока: игрок и промежуточная точка дрожат на
        // каждый шаг, и сравнение по equals запускало поиск по десять раз в
        // секунду, не давая ни одному досчитаться.
        if (this.цель == null || this.цель.distSqr(новаяЦель) >= 9.0
                || who.trip() != this.trip || who.tickCount > this.идтиДо) {
            who.WalkTo(новаяЦель);
            this.trip = who.trip();
            this.цель = новаяЦель.immutable();
            this.идтиДо = who.tickCount + 200L;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        Player хозяин = Маршрут.хозяин(who);
        return who.tickCount >= this.конец || хозяин == null || хозяин.distanceToSqr(who) <= 1024.0 || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        this.поиск = null;
        who.вплавь(false);
        McFriend.LOGGER.info("Боря: переход по маршруту завершён, шагов {}", this.путь.size());
    }
}
