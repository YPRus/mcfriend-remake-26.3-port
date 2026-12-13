/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;

@Environment(value=EnvType.CLIENT)
public final class Bubbles {
    private static final float ВЫШЕ = 0.5f;
    private static final double ДАЛЕКО = 24.0;
    private static final double СЛЫШНО = 32.0;
    private static final int ШИРИНА = 140;
    private static final int СТРОК = 3;
    private static final int ФОН = Integer.MIN_VALUE;
    private static final int БЕЛЫЙ = -1;
    private static final int ПУСТО = 0;
    private static final int ЯРКО = 0xF000F0;
    private static final Map<Integer, Integer> СКАЗАННОЕ = new HashMap<Integer, Integer>();

    private Bubbles() {
    }

    static List<FormattedCharSequence> lines(Entity who) {
        Speaks говорящий;
        block8: {
            block7: {
                if (!(who instanceof Speaks)) break block7;
                говорящий = (Speaks)who;
                if (!who.isInvisible()) break block8;
            }
            return List.of();
        }
        Bubble облако = говорящий.bubble();
        String текст = облако.текст();
        if (текст == null || текст.isEmpty()) {
            return List.of();
        }
        Minecraft игра = Minecraft.getInstance();
        EntityRenderDispatcher рисует = игра.getEntityRenderDispatcher();
        if (рисует.distanceToSqr(who) > 576.0) {
            return List.of();
        }
        List<FormattedCharSequence> строки = игра.font.split(Component.literal(текст), 140);
        return строки.subList(0, Math.min(3, строки.size()));
    }

    static void submit(BoryaRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        List<FormattedCharSequence> строки = state.bubbleLines;
        if (строки.isEmpty()) return;
        Font шрифт = Minecraft.getInstance().font;
        int всего = строки.size();
        pose.pushPose();
        pose.translate(0.0f, state.boundingBoxHeight + 0.5f, 0.0f);
        pose.rotate(camera.orientation);
        pose.scale(0.025f, -0.025f, 0.025f);
        int высота = всего * 9;
        for (int i = 0; i < всего; ++i) {
            FormattedCharSequence строка = строки.get(i);
            float слева = (float)(-шрифт.width(строка)) / 2.0f;
            float сверху = i * 9 - высота;
            collector.submitText(pose, слева, сверху, строка, false, Font.DisplayMode.NORMAL, 0xF000F0, 0, Integer.MIN_VALUE, 0);
            collector.submitText(pose, слева, сверху, строка, true, Font.DisplayMode.NORMAL, 0xF000F0, -1, 0, 0);
        }
        pose.popPose();
    }

    public static void слушать(Minecraft игра) {
        if (игра.player == null || игра.level == null) {
            return;
        }
        // Раньше перебирались ВСЕ загруженные сущности мира каждый клиентский
        // тик. Достаточно тех, кто в радиусе слышимости вокруг игрока.
        for (Entity рядом : игра.level.getEntities(игра.player, игра.player.getBoundingBox().inflate(32.0), entity -> true)) {
            if (!(рядом instanceof Speaks)) continue;
            Speaks говорит = (Speaks)рядом;
            if (рядом.distanceToSqr((Entity)игра.player) > 1024.0) continue;
            Bubble облако = говорит.bubble();
            int номер = облако.номер();
            Integer было = СКАЗАННОЕ.put(рядом.getId(), номер);
            if (было == null || было == номер || облако.текст().isEmpty() && !"мурчит".equals(облако.настроение())) continue;
            Sounds.мяу(рядом, облако.настроение());
        }
    }
}
