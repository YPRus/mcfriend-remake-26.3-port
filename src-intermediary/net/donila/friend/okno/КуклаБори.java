/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.ОкноБориФигура;
import net.minecraft.class_1268;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2350;
import net.minecraft.class_2945;
import net.minecraft.class_3532;

public class КуклаБори
extends BoryaEntity {
    private float плавает;
    private float плавалО;
    private boolean вВоде;
    private class_2350 кровать;
    private boolean приняла;

    public КуклаБори(class_1937 мир) {
        super((class_1299<? extends BoryaEntity>)ModEntities.BORYA, мир);
    }

    public void принять(ОкноБориФигура ф) {
        for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < ф.вещи().size(); ++i) {
            class_1304 место = ОкноБориФигура.МЕСТА.get(i);
            class_1799 пришла = ф.вещи().get(i);
            if (class_1799.method_7973((class_1799)this.method_6118(место), (class_1799)пришла)) continue;
            this.method_5673(место, пришла.method_7972());
        }
        class_2945.class_2946<?>[] мои = ((SynchedEntityDataAccess)this.method_5841()).mcfriend$все();
        ArrayList новые = new ArrayList();
        for (class_2945.class_7834<?> ч : ф.числа()) {
            class_2945.class_2946<?> моё = ч.comp_1115() >= 0 && ч.comp_1115() < мои.length ? мои[ч.comp_1115()] : null;
            if (моё == null || моё.method_12797().comp_2328() != ч.comp_1116() || КуклаБори.равны(моё.method_12794(), ч.comp_1117())) continue;
            новые.add(ч);
        }
        if (!новые.isEmpty()) {
            this.method_5841().method_12779(новые);
        }
        if (this.приняла) {
            this.field_6014 = this.method_23317();
            this.field_6036 = this.method_23318();
            this.field_5969 = this.method_23321();
        } else {
            this.field_6014 = ф.x();
            this.field_6036 = ф.y();
            this.field_5969 = ф.z();
        }
        this.method_5814(ф.x(), ф.y(), ф.z());
        this.field_5982 = this.приняла ? this.method_36454() : ф.поворот();
        this.field_6004 = this.приняла ? this.method_36455() : ф.наклон();
        this.field_6220 = this.приняла ? this.field_6283 : ф.тело();
        this.field_6259 = this.приняла ? this.field_6241 : ф.голова();
        this.method_36456(ф.поворот());
        this.method_36457(ф.наклон());
        this.field_6283 = ф.тело();
        this.field_6241 = ф.голова();
        this.method_29242(false);
        if (this.приняла && ф.боль() > this.field_6235) {
            this.field_42108.method_48567(1.5f);
        }
        this.field_6229 = this.приняла ? this.field_6251 : ф.замах();
        this.field_6251 = ф.замах();
        this.field_6266 = ф.правой() ? class_1268.field_5808 : class_1268.field_5810;
        this.field_6235 = ф.боль();
        this.field_6213 = ф.смерть();
        this.плавалО = this.приняла ? this.плавает : ф.плавает();
        this.плавает = ф.плавает();
        this.вВоде = ф.вВоде();
        this.field_6222 = ф.тянет();
        this.кровать = ф.кровать() >= 0 ? class_2350.method_10139((int)ф.кровать()) : null;
        this.field_6012 = ф.тик();
        this.приняла = true;
        if (this.method_37908().field_9236) {
            this.eyes().tick();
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

    public float method_6024(float доля) {
        return class_3532.method_16439((float)доля, (float)this.плавалО, (float)this.плавает);
    }

    public boolean method_5799() {
        return this.вВоде;
    }

    @Override
    public class_2350 method_18401() {
        return this.кровать;
    }
}

