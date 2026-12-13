/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2680;

public final class Постройка {
    static final int ПОМНИТ = 512;
    private final List<class_2338> блоки = new ArrayList<class_2338>();

    public void положил(class_2338 где) {
        this.блоки.remove(где);
        this.блоки.add(где.method_10062());
        while (this.блоки.size() > 512) {
            this.блоки.remove(0);
        }
    }

    public List<class_2338> блоки() {
        return Collections.unmodifiableList(this.блоки);
    }

    void забыть(class_2338 где) {
        this.блоки.remove(где);
    }

    static boolean стоит(class_1937 мир, class_2338 где) {
        class_2680 s = мир.method_8320(где);
        return s.method_27852(class_2246.field_10445) || s.method_27852(class_2246.field_10566);
    }

    public void save(class_2487 tag) {
        long[] всё = new long[this.блоки.size()];
        for (int i = 0; i < всё.length; ++i) {
            всё[i] = this.блоки.get(i).method_10063();
        }
        tag.method_10564("Постройка", всё);
    }

    public void load(class_2487 tag) {
        this.блоки.clear();
        for (long где : tag.method_10565("Постройка")) {
            this.блоки.add(class_2338.method_10092((long)где));
        }
    }
}

