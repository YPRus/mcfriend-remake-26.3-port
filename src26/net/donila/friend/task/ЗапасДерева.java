/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.КопаетКамень;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public final class ЗапасДерева {
    static final int СЧИТАТЬ = 20;
    static final long НЕТ_ДЕРЕВЬЕВ = 12000L;
    private final List<ДеревянныеВещи.Заказ> нужны = new ArrayList<ДеревянныеВещи.Заказ>();
    private long камняНетДо = -1L;
    static final long НЕТ_КАМНЯ = 12000L;
    private boolean камняПросил;
    private int копатьКамня;
    private boolean камняРядом;
    private BlockPos лесенка;
    private Direction лесенкаКуда = Direction.NORTH;
    private int лесенкаГлубже;
    final List<BlockPos> безКамня = new ArrayList<BlockPos>();
    private Player тыСтоишь;
    private Vec3 тыГде;
    private long тыСтоишьС;
    private Vec3 рядомПустоГде;
    private BoryaEntity.Подобрал видел;
    private long нетДеревьевДо = -1L;
    private boolean просилДерево;
    private BlockPos уличныйВерстак;
    String вопрос = "";
    String ответ = "";
    public static final String ВЕРСТАК = "верстак";
    public static final String ПОКАЖУ = "покажу";
    public static final String ГДЕ_ХОЧЕШЬ = "где хочешь";
    private UUID показывает;
    private BlockPos показано;
    private int вОкне;
    private int перемен;
    private boolean делатьРядом;
    private static final double ТЫ_РЯДОМ = 16.0;

    public boolean камняНет(ServerLevel мир) {
        return мир.getGameTime() < this.камняНетДо;
    }

    public void камняНетРядом(ServerLevel мир) {
        this.камняНетДо = мир.getGameTime() + 12000L;
        McFriend.LOGGER.info("Боря: добыча — камня до 64 блоков от дома нет, не ищу до {}", this.камняНетДо);
    }

    boolean камняПросил() {
        return this.камняПросил;
    }

    void попросилКамень() {
        this.камняПросил = true;
    }

    int копатьКамня() {
        return this.копатьКамня;
    }

    void копатьКамня(int сколько) {
        this.копатьКамня = Math.max(0, сколько);
    }

    boolean камняРядом() {
        return this.камняРядом;
    }

    void камняРядомПусто() {
        this.рядомПустоГде = this.тыГде;
        this.камняРядом = false;
    }

    void камняРядомХватит() {
        this.камняРядом = false;
    }

    Player тыСтоишь() {
        return this.тыСтоишь;
    }

    BlockPos лесенка() {
        return this.лесенка;
    }

    Direction лесенкаКуда() {
        return this.лесенкаКуда;
    }

    int лесенкаГлубже() {
        return this.лесенкаГлубже;
    }

    void лесенка(BlockPos верх, Direction куда, int глубже) {
        this.лесенка = верх == null ? null : верх.immutable();
        this.лесенкаКуда = куда;
        this.лесенкаГлубже = глубже;
    }

    public boolean ждётПоказа(UUID кто) {
        return кто != null && кто.equals(this.показывает) && this.показано == null;
    }

    public boolean показЖдёт() {
        return this.показывает != null && this.показано == null || ВЕРСТАК.equals(this.вопрос) && ПОКАЖУ.equals(this.ответ);
    }

    void ждатьПоказа(UUID кто) {
        this.показывает = кто;
        this.показано = null;
    }

    public void показал(BlockPos где) {
        this.показано = где.immutable();
    }

    BlockPos показано() {
        return this.показано;
    }

    void показКончен() {
        this.показывает = null;
        this.показано = null;
    }

    public List<ДеревянныеВещи.Заказ> нужны() {
        return this.нужны;
    }

    public int вещиВОкне() {
        return this.вОкне;
    }

    private static int маска(List<ДеревянныеВещи.Заказ> вещи) {
        int маска = 0;
        for (ДеревянныеВещи.Заказ в : вещи) {
            маска |= в.бит();
        }
        return маска;
    }

    public int перемен() {
        return this.перемен;
    }

    public boolean ждётОтвета() {
        return ВЕРСТАК.equals(this.вопрос);
    }

    public boolean ждётТвоегоОтвета() {
        return ВЕРСТАК.equals(this.вопрос) && this.ответ.isEmpty();
    }

    public void ответил(String что) {
        if (this.ждётОтвета()) {
            this.ответ = что;
        }
    }

    public boolean просит(BoryaEntity who, ItemStack s) {
        if (this.нужны.isEmpty() || !ДеревянныеВещи.добыча()) {
            return false;
        }
        for (ДеревянныеВещи.Заказ з : this.нужны) {
            if (!ДеревянныеВещи.годна(з.вещь(), s) || з.ступень() != ДеревянныеВещи.Ступень.ДЕРЕВО && ДеревянныеВещи.хуже(з.вещь(), List.of(s), з.ступень())) continue;
            return true;
        }
        if (ДеревянныеВещи.камень(s)) {
            return ДеревянныеВещи.камняУНего(who) < ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(this.нужны));
        }
        return ДеревянныеВещи.дерево(s) && !ДеревянныеВещи.хватит(ДеревянныеВещи.вМешке(who), this.нужны, false);
    }

    boolean деревьевНет(ServerLevel мир) {
        return мир.getGameTime() < this.нетДеревьевДо;
    }

    public void нетДеревьев(ServerLevel мир) {
        this.нетДеревьевДо = мир.getGameTime() + 12000L;
        McFriend.LOGGER.info("Боря: добыча — деревьев нет, в поход не раньше {}", this.нетДеревьевДо);
    }

    boolean просилДерево() {
        return this.просилДерево;
    }

    void попросилДерево() {
        this.просилДерево = true;
    }

    BlockPos уличныйВерстак() {
        return this.уличныйВерстак;
    }

    void уличныйВерстак(BlockPos где) {
        this.уличныйВерстак = где == null ? null : где.immutable();
    }

    public void тик(BoryaEntity who) {
        List<ДеревянныеВещи.Заказ> теперь;
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        List<ДеревянныеВещи.Заказ> list = теперь = who.tickCount % 20 == 0 ? ДеревянныеВещи.нужныВсегда(who) : null;
        if (теперь != null) {
            this.вОкне = ЗапасДерева.маска(теперь);
        }
        if (!ДеревянныеВещи.добыча()) {
            this.нужны.clear();
            this.вопрос = "";
            this.ответ = "";
            return;
        }
        BoryaEntity.Подобрал п = who.подобрал();
        if (п != null && п != this.видел) {
            this.видел = п;
            this.подарок(who, п);
            if (п.от() != null && (ДеревянныеВещи.дерево(п.что()) || ДеревянныеВещи.камень(п.что()) || ДеревянныеВещи.Вещь.из(п.что()) != null)) {
                ++this.перемен;
            }
        }
        if (теперь == null) {
            return;
        }
        if (!теперь.equals(this.нужны)) {
            McFriend.LOGGER.info("Боря: добыча — нужно {} (было {})", теперь, this.нужны);
            this.нужны.clear();
            this.нужны.addAll(теперь);
            ++this.перемен;
        }
        if (!this.деревьевНет(мир)) {
            this.просилДерево = false;
        }
        if (ДеревянныеВещи.каменные(this.нужны).isEmpty() || ДеревянныеВещи.камняУНего(who) >= ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(this.нужны))) {
            this.камняПросил = false;
            this.копатьКамня = 0;
        }
        this.тыСтоишь(мир, who);
        this.камняРядом = this.считатьКамняРядом(мир, who);
        this.делатьРядом = !this.камняРядом && this.считатьДелатьРядом(мир, who);
    }

    boolean делатьРядом() {
        return this.делатьРядом;
    }

    private boolean считатьДелатьРядом(ServerLevel мир, BoryaEntity who) {
        boolean верстак;
        Follow за;
        if (who.дом().дом() != null || this.нужны.isEmpty() || this.тыСтоишь == null || мир.getGameTime() - this.тыСтоишьС < 60L || who.ordered() || who.isSleeping() || who.isInWater() || who.вОбмороке() || who.злится() || (double)who.distanceTo((Entity)this.тыСтоишь) > 16.0) {
            return false;
        }
        Task task = who.tasks().current();
        if (!(task instanceof Follow) || !(за = (Follow)task).стоитРядом(who)) {
            return false;
        }
        List<ДеревянныеВещи.Заказ> делать = ДеревянныеВещи.сделаетИз(who, мир, this.нужны, ДеревянныеВещи.камняУНего(who));
        boolean bl = верстак = ДеревянныеВещи.верстакВМешке(who) || ДеревянныеВещи.верстакРядом(мир, who.blockPosition()) != null;
        return !делать.isEmpty() && ДеревянныеВещи.хватит(ДеревянныеВещи.вМешке(who), делать, !верстак);
    }

    private void тыСтоишь(ServerLevel мир, BoryaEntity who) {
        Player ты = мир.getNearestPlayer((Entity)who, 16.0);
        if (ты == null || ты.isSpectator()) {
            this.тыСтоишь = null;
            this.тыГде = null;
            return;
        }
        if (ты != this.тыСтоишь || this.тыГде == null || ты.position().distanceTo(this.тыГде) > 1.0) {
            this.тыСтоишь = ты;
            this.тыГде = ты.position();
            this.тыСтоишьС = мир.getGameTime();
        }
    }

    private boolean считатьКамняРядом(ServerLevel мир, BoryaEntity who) {
        Follow за;
        if (who.дом().дом() != null || this.тыСтоишь == null || мир.getGameTime() - this.тыСтоишьС < 60L || this.тыГде == this.рядомПустоГде || who.запасБлоков().отпущен()) {
            return false;
        }
        if (who.ordered() || who.isSleeping() || who.isInWater() || who.вОбмороке() || who.злится() || (double)who.distanceTo((Entity)this.тыСтоишь) > 16.0 || Кирка.ступеньКирки() < 1 || !who.естьКирка()) {
            return false;
        }
        if (!ЗапасБлоков.днём(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 5.0 || мир.isRaining() && мир.isRainingAt(this.тыСтоишь.blockPosition().above())) {
            return false;
        }
        Task дело = who.tasks().current();
        if (!(дело == null || дело instanceof NothingToDo || дело instanceof КопаетКамень || дело instanceof Follow && (за = (Follow)дело).стоитРядом(who))) {
            return false;
        }
        return !ДеревянныеВещи.ждутКамня(this.нужны, ДеревянныеВещи.камняУНего(who)).isEmpty();
    }

    private void подарок(BoryaEntity who, BoryaEntity.Подобрал п) {
        if (п.от() == null || this.нужны.isEmpty()) {
            return;
        }
        if (ДеревянныеВещи.камень(п.что())) {
            if (ЗапасДерева.камняНеХватало(who, п, this.нужны)) {
                who.ответить(Lines.КАМЕНЬ_СПАСИБО, п.от());
            }
            McFriend.LOGGER.info("Боря: добыча — ты дал камня {} {}, у меня теперь {}", new Object[]{п.что().getCount(), п.что().getItem(), ДеревянныеВещи.камняУНего(who)});
            return;
        }
        if (!ДеревянныеВещи.дерево(п.что())) {
            return;
        }
        ДеревянныеВещи.Дерево сейчас = ДеревянныеВещи.вМешке(who);
        int было = Math.max(0, сейчас.вДосках() - ЗапасДерева.вДосках(п.что()));
        if (было < ДеревянныеВещи.досокНа(this.нужны, false, сейчас.палок())) {
            who.ответить(Lines.ИНСТР_СПАСИБО, п.от());
        }
        McFriend.LOGGER.info("Боря: добыча — ты дал {} {}, досок было {}", new Object[]{п.что().getCount(), п.что().getItem(), было});
    }

    static boolean камняНеХватало(BoryaEntity who, BoryaEntity.Подобрал п, List<ДеревянныеВещи.Заказ> нужны) {
        if (!ДеревянныеВещи.добыча() || !ДеревянныеВещи.камень(п.что())) {
            return false;
        }
        int было = Math.max(0, ДеревянныеВещи.камняУНего(who) - п.что().getCount());
        return было < ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(нужны));
    }

    private static int вДосках(ItemStack s) {
        if (ДеревянныеВещи.бревно(s)) {
            return s.getCount() * 4;
        }
        return ДеревянныеВещи.доска(s) ? s.getCount() : 0;
    }

    public void сохранить(CompoundTag t) {
        t.putLong("ДеревоНетДо", this.нетДеревьевДо);
        t.putBoolean("ДеревоПросил", this.просилДерево);
        if (this.уличныйВерстак != null) {
            t.putLong("ДеревоУличныйВерстак", this.уличныйВерстак.asLong());
        }
        t.putLong("КаменьНетДо", this.камняНетДо);
        t.putBoolean("КаменьПросил", this.камняПросил);
        if (this.лесенка != null) {
            t.putLong("КаменьЛесенка", this.лесенка.asLong());
            t.putInt("КаменьЛесенкаКуда", this.лесенкаКуда.get2DDataValue());
            t.putInt("КаменьЛесенкаГлубже", this.лесенкаГлубже);
        }
    }

    public void прочитать(CompoundTag t, long сейчас) {
        this.нетДеревьевДо = t.contains("ДеревоНетДо") ? Math.min(t.getLongOr("ДеревоНетДо", 0L), сейчас + 12000L) : -1L;
        this.просилДерево = t.getBooleanOr("ДеревоПросил", false);
        this.уличныйВерстак = t.contains("ДеревоУличныйВерстак") ? BlockPos.of((long)t.getLongOr("ДеревоУличныйВерстак", 0L)) : null;
        this.камняНетДо = t.contains("КаменьНетДо") ? Math.min(t.getLongOr("КаменьНетДо", 0L), сейчас + 12000L) : -1L;
        this.камняПросил = t.getBooleanOr("КаменьПросил", false);
        this.лесенка = t.contains("КаменьЛесенка") ? BlockPos.of((long)t.getLongOr("КаменьЛесенка", 0L)) : null;
        this.лесенкаКуда = Direction.from2DDataValue((int)t.getIntOr("КаменьЛесенкаКуда", 0));
        this.лесенкаГлубже = t.getIntOr("КаменьЛесенкаГлубже", 0);
    }
}

