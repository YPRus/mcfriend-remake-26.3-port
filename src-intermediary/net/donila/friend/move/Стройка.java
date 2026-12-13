/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.List;
import net.donila.friend.move.Hazard;
import net.minecraft.class_2338;

public final class Стройка
implements Hazard {
    private final List<class_2338> блоки;

    public Стройка(List<class_2338> блоки) {
        this.блоки = блоки;
    }

    @Override
    public int body(class_2338 feet) {
        int ближе = Integer.MAX_VALUE;
        for (class_2338 блок : this.блоки) {
            ближе = Math.min(ближе, Math.max(Math.abs(блок.method_10263() - feet.method_10263()), Math.max(Math.abs(блок.method_10264() - feet.method_10264()), Math.abs(блок.method_10260() - feet.method_10260()))));
        }
        return ближе;
    }

    @Override
    public double toll(class_2338 feet, double walkCost) {
        return 0.0;
    }
}

