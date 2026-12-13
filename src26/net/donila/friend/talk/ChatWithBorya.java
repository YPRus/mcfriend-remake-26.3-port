package net.donila.friend.talk;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Llm;
import net.donila.friend.mind.Settings;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

/**
 * Боря отвечает на обычный чат игроков через модель из Llm.
 * Слушает серверный чат, находит ближайшего Борю в пределах hearingRange
 * и асинхронно запрашивает ответ; в мир ответ возвращается на серверном потоке.
 */
public final class ChatWithBorya {
    private static final Map<UUID, Long> ПОСЛЕДНИЙ = new ConcurrentHashMap<>();
    private static final String СИСТЕМА =
        "Ты — Боря, добрый пушистый кот из Minecraft-мода. Ты живёшь рядом с игроком, " +
        "помогаешь по шахте, грядкам и зверям, немного боишься темноты, но храбрый. " +
        "Отвечай коротко, по-русски, одной-двумя фразами (до 140 символов), " +
        "тепло и по-дружески. Не используй переводы строк и не добавляй пояснений.";

    private ChatWithBorya() {
    }

    public static void register() {
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            Settings s = Settings.get();
            if (!s.enabled || !s.boryaAi) {
                return;
            }
            String текст = message.signedContent().trim();
            if (текст.isEmpty() || текст.startsWith("/")) {
                return;
            }
            long сейчас = System.currentTimeMillis();
            Long было = ПОСЛЕДНИЙ.get(sender.getUUID());
            if (было != null && сейчас - было < (long)Math.max(2, s.aiPauseSeconds) * 1000L) {
                return;
            }
            ServerLevel мир = sender.level();
            List<BoryaEntity> список = мир.getEntitiesOfClass(
                BoryaEntity.class,
                new AABB(sender.blockPosition()).inflate(Math.max(4.0, s.hearingRange)),
                з -> з.isAlive() && !з.вОбмороке() && !з.isSleeping());
            if (список.isEmpty()) {
                return;
            }
            список.removeIf(з -> !з.мой((Player)sender));
            if (список.isEmpty()) {
                return;
            }
            BoryaEntity боря = список.get(0);
            for (BoryaEntity з : список) {
                if (з.distanceTo(sender) < боря.distanceTo(sender)) {
                    боря = з;
                }
            }
            ПОСЛЕДНИЙ.put(sender.getUUID(), сейчас);
            final BoryaEntity цель = боря;
            String реплика = "Игрок " + sender.getName().getString() + " говорит: " + текст;
            Llm.спросить(СИСТЕМА, реплика,
                ответ -> мир.getServer().execute(() -> {
                    String коротко = ответ.replace('\n', ' ').replace('\r', ' ');
                    if (коротко.length() > 160) {
                        коротко = коротко.substring(0, 160);
                    }
                    цель.bubble().сказать(коротко, "спокойно", ChatWithBorya.class);
                    McFriend.LOGGER.info("Боря: ответил на чат: {}", коротко);
                }),
                ошибка -> { /* уже залогировано в Llm */ });
        });
    }
}
