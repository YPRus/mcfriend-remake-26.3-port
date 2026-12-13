/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.wheel.Wheel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;

public final class СамПросится {
    static final double РЯДОМ = 16.0;
    static final long ДЕНЬ_С = 1000L;
    static final long ДЕНЬ_ДО = 11000L;
    private static final boolean НА_СТЕНДЕ = System.getProperty("fabric-api.gametest") != null;
    static final int ТОЛЬКО_ПОЯВИЛСЯ = 40;
    private long деньЖребия = -1L;
    private boolean хочетВШахту;
    private boolean просится;
    private boolean ждётОтвета;
    private long ждётОтветаС = -1L;
    private long деньВШахте = -1L;
    static final double ДРАЛИСЬ_РЯДОМ = 32.0;
    private long ночьЖребия = -1L;
    private boolean хочетДраться;
    private boolean проситсяДраться;
    private long ночьПросьбы = -1L;
    private long ночьДраки = -1L;
    static final int ОПОВЕЩЕНИЙ = 6;
    private int оповещений;
    private String оповещение = "";

    public int оповещений() {
        return this.оповещений;
    }

    public String оповещение() {
        return this.оповещение;
    }

    void оповестить(BoryaEntity who, Player ты, String какое) {
        if (!(ты instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer игрок = (ServerPlayer)ты;
        int n = 1 + who.getRandom().nextInt(6);
        if (("mcfriend.ask." + какое + "." + n).equals(this.оповещение)) {
            n = n % 6 + 1;
        }
        this.оповещение = "mcfriend.ask." + какое + "." + n;
        ++this.оповещений;
        игрок.sendSystemMessage((Component)Component.translatable((String)this.оповещение, (Object[])new Object[]{Component.keybind((String)"key.mcfriend.wheel")}).withStyle(ChatFormatting.GREEN));
        McFriend.LOGGER.info("Боря: оповещение тебе в чат — {}", this.оповещение);
    }

    static long день(ServerLevel мир) {
        return мир.getDefaultClockTime() / 24000L;
    }

    void tick(BoryaEntity who, boolean вместеВШахте) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        if (вместеВШахте) {
            this.деньВШахте = СамПросится.день(мир);
        }
        if (Sleep.ночь(мир) && who.tasks().current() instanceof Fight && this.ночьДраки != СамПросится.день(мир) && who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 32.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive()) != null) {
            this.ночьДраки = СамПросится.день(мир);
            McFriend.LOGGER.info("Боря: ночью дерусь, а ты рядом — дрались вместе: этой и следующей ночью тренироваться не прошусь");
        }
    }

    public boolean проситсяДраться() {
        return this.проситсяДраться;
    }

    boolean пораДраться(BoryaEntity who) {
        ServerLevel мир;
        block7: {
            block6: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block6;
                мир = (ServerLevel)Level;
                if (who.tickCount >= 40 && OpenSkills.бой() && !FightProgress.взят("м3") && Sleep.ночь(мир)) break block7;
            }
            return false;
        }
        long ночь = СамПросится.день(мир);
        if (this.ночьЖребия != ночь) {
            this.ночьЖребия = ночь;
            this.хочетДраться = !НА_СТЕНДЕ && who.getRandom().nextBoolean();
            McFriend.LOGGER.info("Боря: жребий ночи {} — тренироваться драться {}", ночь, (this.хочетДраться ? "попрошусь" : "не прошусь"));
        }
        if (!this.хочетДраться || this.ночьДраки >= 0L && this.ночьДраки >= ночь - 1L) {
            return false;
        }
        if (who.isSleeping() || who.вОбмороке() || who.погиб() || who.ordered() || !СамПросится.безДела(who) || who.meters().value("сытость") < 5.0 || Tiredness.устал(who) || who.шахта().нельзяЗаТобой() || who.шахта().заперта() || Wheel.ждётОтвета(who)) {
            return false;
        }
        Player ты = СамПросится.тыРядом(who);
        return ты != null && !Where.подЗемлёй(мир, who.blockPosition()) && !Where.подЗемлёй(мир, ты.blockPosition());
    }

    void началНочью() {
        this.проситсяДраться = true;
    }

    void попросилсяНочью(BoryaEntity who) {
        this.проситсяДраться = false;
        this.хочетДраться = false;
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.ночьПросьбы = СамПросится.день(мир);
        }
    }

    void неПопросилсяНочью(BoryaEntity who, String почему) {
        this.проситсяДраться = false;
        this.хочетДраться = false;
        McFriend.LOGGER.info("Боря: шёл проситься тренироваться — {}: этой ночью не прошусь", почему);
    }

    void проситьНочьюСнова() {
        this.проситсяДраться = false;
    }

    public boolean тренировочнаяНочь(BoryaEntity who) {
        ServerLevel мир;
        Level Level;
        return this.ночьПросьбы >= 0L && (Level = who.level()) instanceof ServerLevel && this.ночьПросьбы == СамПросится.день(мир = (ServerLevel)Level) && Sleep.ночь(мир);
    }

    public boolean хотелДраться(BoryaEntity who) {
        return this.тренировочнаяНочь(who) && this.ночьДраки != this.ночьПросьбы;
    }

    public void жребийНочи(BoryaEntity who, boolean выпал) {
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.ночьЖребия = СамПросится.день(мир);
            this.хочетДраться = выпал;
            this.проситсяДраться = false;
            this.ночьПросьбы = -1L;
            this.ночьДраки = -1L;
        }
    }

    public void прошлойНочьюДрались(BoryaEntity who) {
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.ночьДраки = СамПросится.день(мир) - 1L;
        }
    }

    public boolean дралисьЭтойНочью(BoryaEntity who) {
        ServerLevel мир;
        Level Level;
        return this.ночьДраки >= 0L && (Level = who.level()) instanceof ServerLevel && this.ночьДраки == СамПросится.день(мир = (ServerLevel)Level);
    }

    public boolean проситсяВШахту() {
        return this.просится;
    }

    public boolean ждётОтветаВШахту() {
        return this.просится && this.ждётОтвета;
    }

    private static Player тыРядом(BoryaEntity who) {
        Player ты = who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
        return ты != null && !ты.isSleeping() ? ты : null;
    }

    private static boolean безДела(BoryaEntity who) {
        Follow за;
        Task сейчас = who.tasks().current();
        return сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof Follow && (за = (Follow)сейчас).стоитРядом(who);
    }

    boolean пораВШахту(BoryaEntity who) {
        ServerLevel мир;
        block8: {
            block7: {
                Level Level = who.level();
                if (!(Level instanceof ServerLevel)) break block7;
                мир = (ServerLevel)Level;
                if (who.tickCount >= 40 && OpenSkills.шахта() && !MineProgress.взят("сам") && !Появление.первыеДни((Level)мир)) break block8;
            }
            return false;
        }
        long сегодня = СамПросится.день(мир);
        if (this.деньЖребия != сегодня) {
            this.деньЖребия = сегодня;
            this.хочетВШахту = !НА_СТЕНДЕ && who.getRandom().nextBoolean();
            McFriend.LOGGER.info("Боря: жребий дня {} — в шахту сегодня {}", сегодня, (this.хочетВШахту ? "попрошусь" : "не прошусь"));
        }
        if (!this.хочетВШахту) {
            return false;
        }
        long час = мир.getDefaultClockTime() % 24000L;
        if (час < 1000L || час >= 11000L || this.деньВШахте >= сегодня - 1L && this.деньВШахте >= 0L) {
            return false;
        }
        if (who.isSleeping() || who.вОбмороке() || who.погиб() || who.ordered() || !СамПросится.безДела(who) || who.погода().снаружиДождь() || who.meters().value("сытость") < 5.0 || Tiredness.шагом(who) || who.шахта().нельзяЗаТобой() || who.шахта().заперта() || Wheel.ждётОтвета(who)) {
            return false;
        }
        Player ты = СамПросится.тыРядом(who);
        return ты != null && !Where.подЗемлёй(мир, who.blockPosition()) && !Where.подЗемлёй(мир, ты.blockPosition());
    }

    void начал() {
        this.просится = true;
        this.ждётОтвета = false;
        this.ждётОтветаС = -1L;
    }

    void попросился() {
        this.ждётОтвета = true;
        this.ждётОтветаС = -1L;
    }

    void проситьСнова() {
        this.просится = false;
        this.ждётОтвета = false;
        this.ждётОтветаС = -1L;
    }

    boolean ждётДолго(long сейчас) {
        if (!this.ждётОтвета) {
            return false;
        }
        if (this.ждётОтветаС < 0L) {
            this.ждётОтветаС = сейчас;
        }
        return сейчас - this.ждётОтветаС >= 400L;
    }

    private void кончил() {
        this.просится = false;
        this.ждётОтвета = false;
        this.ждётОтветаС = -1L;
        this.хочетВШахту = false;
    }

    void ответ(BoryaEntity who, boolean пошли) {
        if (!this.ждётОтветаВШахту()) {
            return;
        }
        this.кончил();
        if (пошли) {
            who.flip("ходить за мной", true);
            Remark.сказать(who, Lines.ШАХТА_ДНЁМ_ПОШЛИ, null);
            McFriend.LOGGER.info("Боря: колесо — «Пошли»: «Иди за мной» включена, идём в шахту");
            return;
        }
        Remark.сказать(who, Lines.ШАХТА_ДНЁМ_НЕТ, null);
        McFriend.LOGGER.info("Боря: колесо — «Нет»: в шахту сегодня больше не прошусь");
    }

    void промолчал(BoryaEntity who) {
        if (!this.просится) {
            return;
        }
        boolean сказал = Remark.сказать(who, Lines.ШАХТА_ДНЁМ_НЕТ, null);
        this.кончил();
        McFriend.LOGGER.info("Боря: просился в шахту — не ответил за {} секунд: как «Нет», {}; сегодня больше не прошусь", 20L, (сказал ? "фраза, как на «Нет»" : "фразу сказать не вышло"));
    }

    void неОтветил(BoryaEntity who, String почему) {
        if (!this.просится) {
            return;
        }
        this.кончил();
        McFriend.LOGGER.info("Боря: просился в шахту — {}: как «Нет», молча; сегодня больше не прошусь", почему);
    }

    public void жребий(BoryaEntity who, boolean выпал) {
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.деньЖребия = СамПросится.день(мир);
            this.хочетВШахту = выпал;
            this.просится = false;
            this.ждётОтвета = false;
            this.ждётОтветаС = -1L;
            this.деньВШахте = -1L;
        }
    }

    public void вчераВШахте(BoryaEntity who) {
        Level Level = who.level();
        if (Level instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)Level;
            this.деньВШахте = СамПросится.день(мир) - 1L;
        }
    }

    public boolean хочетВШахту() {
        return this.хочетВШахту;
    }

    void save(CompoundTag tag) {
        tag.putLong("СамДеньЖребия", this.деньЖребия);
        tag.putBoolean("СамХочетВШахту", this.хочетВШахту);
        tag.putLong("СамДеньВШахте", this.деньВШахте);
        tag.putLong("СамНочьЖребия", this.ночьЖребия);
        tag.putBoolean("СамХочетДраться", this.хочетДраться);
        tag.putLong("СамНочьПросьбы", this.ночьПросьбы);
        tag.putLong("СамНочьДраки", this.ночьДраки);
    }

    void load(CompoundTag tag) {
        this.деньЖребия = tag.contains("СамДеньЖребия") ? tag.getLongOr("СамДеньЖребия", 0L) : -1L;
        this.хочетВШахту = tag.getBooleanOr("СамХочетВШахту", false);
        this.деньВШахте = tag.contains("СамДеньВШахте") ? tag.getLongOr("СамДеньВШахте", 0L) : -1L;
        this.ночьЖребия = tag.contains("СамНочьЖребия") ? tag.getLongOr("СамНочьЖребия", 0L) : -1L;
        this.хочетДраться = tag.getBooleanOr("СамХочетДраться", false);
        this.ночьПросьбы = tag.contains("СамНочьПросьбы") ? tag.getLongOr("СамНочьПросьбы", 0L) : -1L;
        this.ночьДраки = tag.contains("СамНочьДраки") ? tag.getLongOr("СамНочьДраки", 0L) : -1L;
        this.проситсяДраться = false;
        this.просится = false;
        this.ждётОтвета = false;
        this.ждётОтветаС = -1L;
    }
}

