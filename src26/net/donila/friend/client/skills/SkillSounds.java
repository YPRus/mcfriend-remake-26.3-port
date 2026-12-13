/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

@Environment(value=EnvType.CLIENT)
final class SkillSounds {
    static final RandomSource СЛУЧАЙ = RandomSource.create();
    static final SoundEvent МУРЧАНИЕ = SoundEvent.createVariableRangeEvent((Identifier)McFriend.id("skills.purr"));
    static final SoundEvent АМЕТИСТ = SoundEvent.createVariableRangeEvent((Identifier)McFriend.id("skills.amethyst"));
    static final SoundEvent РАЙЗЕР = SoundEvent.createVariableRangeEvent((Identifier)McFriend.id("skills.riser"));
    static final SoundEvent СТУК = SoundEvent.createVariableRangeEvent((Identifier)McFriend.id("skills.stone_hit"));
    static Слух слух;

    private SkillSounds() {
    }

    static float случ(double a, double b) {
        return (float)(a + СЛУЧАЙ.nextDouble() * (b - a));
    }

    static float разброс() {
        return СЛУЧАЙ.nextFloat() - СЛУЧАЙ.nextFloat();
    }

    static void звук(net.minecraft.core.Holder<SoundEvent> з, double громкость, double высота) {
        SkillSounds.звук(з.value(), громкость, высота);
    }

    static void звук(SoundEvent з, double громкость, double высота) {
        if (слух != null) {
            слух.звук(з.location().toString(), громкость, высота);
            return;
        }
        Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)з, (float)((float)высота), (float)((float)громкость)));
    }

    @Environment(value=EnvType.CLIENT)
    static interface Слух {
        public void звук(String var1, double var2, double var4);
    }
}

