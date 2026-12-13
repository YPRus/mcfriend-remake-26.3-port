/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;

public record МирЗагружен() implements class_8710
{
    public static final class_8710.class_9154<МирЗагружен> TYPE = new class_8710.class_9154(McFriend.id("world_loaded"));
    public static final class_9139<class_2540, МирЗагружен> CODEC = class_8710.method_56484(МирЗагружен::write, МирЗагружен::read);

    public class_8710.class_9154<? extends class_8710> method_56479() {
        return TYPE;
    }

    private void write(class_2540 buf) {
    }

    private static МирЗагружен read(class_2540 buf) {
        return new МирЗагружен();
    }
}

