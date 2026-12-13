/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;

public record ВерстакПоказ(boolean on, boolean печка) implements class_8710
{
    public static final class_8710.class_9154<ВерстакПоказ> TYPE = new class_8710.class_9154(McFriend.id("table_show"));
    public static final class_9139<class_2540, ВерстакПоказ> CODEC = class_8710.method_56484(ВерстакПоказ::write, ВерстакПоказ::read);

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return TYPE;
    }

    private void write(class_2540 buf) {
        buf.method_52964(this.on);
        buf.method_52964(this.печка);
    }

    private static ВерстакПоказ read(class_2540 buf) {
        return new ВерстакПоказ(buf.readBoolean(), buf.readBoolean());
    }
}

