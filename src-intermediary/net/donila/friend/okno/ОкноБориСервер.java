/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.МирВокругБори;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.donila.friend.task.Task;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Получил;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1263;
import net.minecraft.class_1703;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3908;
import net.minecraft.class_747;
import net.minecraft.class_8710;
import net.minecraft.server.MinecraftServer;

public final class ОкноБориСервер {
    static final int ЧАСТО = 10;
    static final int МИР = 5;

    private ОкноБориСервер() {
    }

    public static void register() {
        ОкноБори.ТИП.getClass();
        PayloadTypeRegistry.playC2S().register(ОкноБориОткрыть.TYPE, ОкноБориОткрыть.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориСостояние.TYPE, ОкноБориСостояние.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориФигура.TYPE, ОкноБориФигура.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориМир.TYPE, ОкноБориМир.CODEC);
        PayloadTypeRegistry.playS2C().register(ОкноБориСущества.TYPE, ОкноБориСущества.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ОкноБориОткрыть.TYPE, (просьба, context) -> context.server().execute(() -> ОкноБориСервер.открыть(context.player())));
        ServerTickEvents.END_SERVER_TICK.register(ОкноБориСервер::тик);
    }

    public static BoryaEntity чей(class_3222 игрок) {
        BoryaEntity тут = игрок.method_51469().method_18198(ModEntities.BORYA, б -> б.method_5805()).stream().min(Comparator.comparingDouble(arg_0 -> ((class_3222)игрок).method_5858(arg_0))).orElse(null);
        if (тут == null && !ДругойМир.верхний((class_1937)игрок.method_51469())) {
            for (class_3218 мир : игрок.field_13995.method_3738()) {
                if (тут != null || !ДругойМир.верхний((class_1937)мир)) continue;
                тут = мир.method_18198(ModEntities.BORYA, б -> б.method_5805()).stream().findFirst().orElse(null);
            }
        }
        return тут;
    }

    static void открыть(class_3222 игрок) {
        BoryaEntity боря = ОкноБориСервер.чей(игрок);
        if (боря == null) {
            игрок.method_7353((class_2561)class_2561.method_43470((String)"Бори в этом мире нет"), true);
            return;
        }
        игрок.method_17355((class_3908)new class_747((id, твой, кто) -> new ОкноБори(id, твой, боря), (class_2561)class_2561.method_43470((String)"Боря")));
        ServerPlayNetworking.send((class_3222)игрок, (class_8710)ОкноБориСостояние.из(боря));
        ServerPlayNetworking.send((class_3222)игрок, (class_8710)ОкноБориФигура.из(боря));
        ServerPlayNetworking.send((class_3222)игрок, (class_8710)ОкноБориСущества.из(боря));
        class_1703 class_17032 = игрок.field_7512;
        if (class_17032 instanceof ОкноБори) {
            ОкноБори окно = (ОкноБори)class_17032;
            ОкноБориСервер.послатьМир(игрок, окно);
        }
    }

    static void послатьМир(class_3222 игрок, ОкноБори окно) {
        ОкноБориМир мир;
        ОкноБориМир окноБориМир = мир = окно.чей() == null ? null : МирВокругБори.что(окно.мир, окно.чей());
        if (мир != null) {
            ServerPlayNetworking.send((class_3222)игрок, (class_8710)мир);
        }
    }

    static Set<Integer> вРуках(BoryaEntity боря) {
        HashSet<Integer> заняты = new HashSet<Integer>();
        int правая = МешокБори.своя(боря.method_6047());
        if (правая >= 0 && правая != 35) {
            заняты.add(правая);
        }
        Task дело = боря.tasks().current();
        if (боря.method_6079().method_31574(class_1802.field_8255) && !(дело instanceof Получил) && !(дело instanceof Вернуть)) {
            заняты.add(34);
        }
        return заняты;
    }

    static void тик(MinecraftServer сервер) {
        Object окно;
        class_1703 class_17032;
        for (class_3222 игрок : сервер.method_3760().method_14571()) {
            class_17032 = игрок.field_7512;
            if (!(class_17032 instanceof ОкноБори) || ((ОкноБори)((Object)(окно = (ОкноБори)class_17032))).чей() == null) continue;
            ServerPlayNetworking.send((class_3222)игрок, (class_8710)ОкноБориФигура.из(((ОкноБори)((Object)окно)).чей()));
            ServerPlayNetworking.send((class_3222)игрок, (class_8710)ОкноБориСущества.из(((ОкноБори)((Object)окно)).чей()));
        }
        if (сервер.method_3780() % 5 == 0) {
            for (class_3222 игрок : сервер.method_3760().method_14571()) {
                class_17032 = игрок.field_7512;
                if (!(class_17032 instanceof ОкноБори)) continue;
                окно = (ОкноБори)class_17032;
                ОкноБориСервер.послатьМир(игрок, (ОкноБори)((Object)окно));
            }
        }
        if (сервер.method_3780() % 10 != 0) {
            return;
        }
        for (class_3218 мир : сервер.method_3738()) {
            окно = мир.method_18198(ModEntities.BORYA, б -> б.method_5805()).iterator();
            while (окно.hasNext()) {
                BoryaEntity боря = (BoryaEntity)окно.next();
                class_1263 class_12632 = боря.bag();
                if (!(class_12632 instanceof МешокБори)) continue;
                МешокБори мешок = (МешокБори)class_12632;
                мешок.прибрать(ОкноБориСервер.вРуках(боря));
            }
        }
        for (class_3222 игрок : сервер.method_3760().method_14571()) {
            class_17032 = игрок.field_7512;
            if (!(class_17032 instanceof ОкноБори) || ((ОкноБори)((Object)(окно = (ОкноБори)class_17032))).чей() == null) continue;
            ServerPlayNetworking.send((class_3222)игрок, (class_8710)ОкноБориСостояние.из(((ОкноБори)((Object)окно)).чей()));
        }
    }
}

