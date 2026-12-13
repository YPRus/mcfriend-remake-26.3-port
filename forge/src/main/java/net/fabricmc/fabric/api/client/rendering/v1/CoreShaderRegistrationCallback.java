package net.fabricmc.fabric.api.client.rendering.v1;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import java.util.function.Consumer;

@FunctionalInterface
public interface CoreShaderRegistrationCallback {
    Event<CoreShaderRegistrationCallback> EVENT = Event.of(new java.util.ArrayList<>());

    void registerShaders(RegistrationContext context);

    interface RegistrationContext {
        void register(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> callback);
    }
}
