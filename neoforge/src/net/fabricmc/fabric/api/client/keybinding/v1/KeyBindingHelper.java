package net.fabricmc.fabric.api.client.keybinding.v1;

import com.mojang.blaze3d.platform.InputConstants;
import net.donila.friend.neoforge.ClientBridge;
import net.minecraft.client.KeyMapping;

public final class KeyBindingHelper {
    private KeyBindingHelper() {}

    public static KeyMapping registerKeyBinding(KeyMapping key) {
        ClientBridge.KEY_MAPPINGS.add(key);
        return key;
    }

    public static InputConstants.Key getBoundKeyOf(KeyMapping key) {
        return key.getKey();
    }
}
