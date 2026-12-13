/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.okno;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.donila.friend.client.okno.ОкноБориScreen;
import net.donila.friend.mixin.FallingBlockAccess;
import net.donila.friend.mixin.HangingAccess;
import net.donila.friend.mixin.ItemAgeAccess;
import net.donila.friend.mixin.OrbAccess;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1303;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1530;
import net.minecraft.class_1540;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2350;
import net.minecraft.class_2945;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_745;
import net.minecraft.class_7923;

@Environment(value=EnvType.CLIENT)
public final class СуществаВОкне {
    private static final Int2ObjectOpenHashMap<class_1297> КОПИИ = new Int2ObjectOpenHashMap();
    private static List<ОкноБориСущества.Существо> последние = List.of();
    private static final ArrayDeque<ОкноБориСущества> ЖДУТ = new ArrayDeque();

    private СуществаВОкне() {
    }

    static void принять(ОкноБориСущества пакет) {
        ЖДУТ.add(пакет);
        while (ЖДУТ.size() > 3) {
            ЖДУТ.poll();
        }
    }

    static void тик() {
        ОкноБориСущества пакет = ЖДУТ.poll();
        if (пакет != null) {
            СуществаВОкне.применитьПакет(пакет);
        }
    }

    private static void применитьПакет(ОкноБориСущества пакет) {
        class_310 игра = class_310.method_1551();
        if (игра.field_1687 == null || !(игра.field_1755 instanceof ОкноБориScreen)) {
            return;
        }
        IntOpenHashSet есть = new IntOpenHashSet();
        for (ОкноБориСущества.Существо с : пакет.кто()) {
            boolean новая;
            есть.add(с.номер());
            class_1297 копия = (class_1297)КОПИИ.get(с.номер());
            boolean bl = новая = копия == null || копия.method_37908() != игра.field_1687 || !class_7923.field_41177.method_10221((Object)копия.method_5864()).equals((Object)с.вид());
            if (новая) {
                копия = СуществаВОкне.сделать(с, игра.field_1687);
                if (копия == null) {
                    КОПИИ.remove(с.номер());
                    continue;
                }
                КОПИИ.put(с.номер(), (Object)копия);
            }
            СуществаВОкне.применить(копия, с, новая);
        }
        КОПИИ.keySet().retainAll((IntCollection)есть);
        последние = пакет.кто();
    }

    private static class_1297 сделать(ОкноБориСущества.Существо с, class_638 мир) {
        if (с.профиль() != null) {
            return new class_745(мир, с.профиль());
        }
        class_1299 вид = (class_1299)class_7923.field_41177.method_10223(с.вид());
        try {
            class_1297 копия = вид.method_5883((class_1937)мир);
            if (копия instanceof class_1540) {
                ((FallingBlockAccess)копия).mcfriend$блок(class_2248.method_9531((int)с.особое()));
            } else if (копия instanceof class_1530) {
                ((HangingAccess)копия).mcfriend$сторона(class_2350.method_10143((int)с.особое()));
            } else if (копия instanceof class_1303) {
                ((OrbAccess)копия).mcfriend$опыт(с.особое());
            }
            return копия;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    private static void применить(class_1297 копия, ОкноБориСущества.Существо с, boolean новая) {
        if (копия instanceof class_1309) {
            class_1309 живое = (class_1309)копия;
            for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < с.вещи().size(); ++i) {
                class_1304 место = ОкноБориФигура.МЕСТА.get(i);
                class_1799 пришла = с.вещи().get(i);
                if (class_1799.method_7973((class_1799)живое.method_6118(место), (class_1799)пришла)) continue;
                живое.method_5673(место, пришла.method_7972());
            }
        }
        class_2945.class_2946<?>[] мои = ((SynchedEntityDataAccess)копия.method_5841()).mcfriend$все();
        ArrayList новые = new ArrayList();
        for (class_2945.class_7834<?> ч : с.числа()) {
            class_2945.class_2946<?> моё = ч.comp_1115() >= 0 && ч.comp_1115() < мои.length ? мои[ч.comp_1115()] : null;
            if (моё == null || моё.method_12797().comp_2328() != ч.comp_1116() || СуществаВОкне.равны(моё.method_12794(), ч.comp_1117())) continue;
            новые.add(ч);
        }
        if (!новые.isEmpty()) {
            копия.method_5841().method_12779(новые);
        }
        копия.field_6014 = новая ? с.x() : копия.method_23317();
        копия.field_6036 = новая ? с.y() : копия.method_23318();
        копия.field_5969 = новая ? с.z() : копия.method_23321();
        копия.field_5982 = новая ? с.поворот() : копия.method_36454();
        копия.field_6004 = новая ? с.наклон() : копия.method_36455();
        копия.method_5814(с.x(), с.y(), с.z());
        копия.method_36456(с.поворот());
        копия.method_36457(с.наклон());
        копия.field_6012 = с.тик();
        if (копия instanceof class_1542) {
            class_1542 предмет = (class_1542)копия;
            ((ItemAgeAccess)предмет).mcfriend$возраст(с.тик());
        }
        if (копия instanceof class_1309) {
            class_1309 живое = (class_1309)копия;
            живое.field_6220 = новая ? с.тело() : живое.field_6283;
            живое.field_6259 = новая ? с.голова() : живое.field_6241;
            живое.field_6283 = с.тело();
            живое.field_6241 = с.голова();
            живое.method_29242(false);
            живое.field_6229 = новая ? с.замах() : живое.field_6251;
            живое.field_6251 = с.замах();
            живое.field_6266 = с.правой() ? class_1268.field_5808 : class_1268.field_5810;
            живое.field_6235 = с.боль();
            живое.field_6213 = с.смерть();
        }
    }

    private static boolean равны(Object было, Object пришло) {
        if (было instanceof class_1799) {
            class_1799 а = (class_1799)было;
            if (пришло instanceof class_1799) {
                class_1799 б = (class_1799)пришло;
                return class_1799.method_7973((class_1799)а, (class_1799)б);
            }
        }
        return Objects.equals(было, пришло);
    }

    static List<class_1297> кого() {
        class_310 игра = class_310.method_1551();
        ArrayList<class_1297> кого = new ArrayList<class_1297>();
        if (игра.field_1687 == null) {
            return кого;
        }
        for (ОкноБориСущества.Существо с : последние) {
            class_1297 само = игра.field_1687.method_8469(с.номер());
            if (само != null && class_7923.field_41177.method_10221((Object)само.method_5864()).equals((Object)с.вид())) {
                кого.add(само);
                continue;
            }
            if (КОПИИ.get(с.номер()) == null) continue;
            кого.add((class_1297)КОПИИ.get(с.номер()));
        }
        return кого;
    }

    static void очистить() {
        ЖДУТ.clear();
        ОкноБориScreen.забытьКуклу();
        КОПИИ.clear();
        последние = List.of();
    }
}

