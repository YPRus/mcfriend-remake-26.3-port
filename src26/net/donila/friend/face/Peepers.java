/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

import net.donila.friend.McFriend;
import net.donila.friend.entity.Атрибуты;
import net.donila.friend.face.EyeWand;
import net.donila.friend.face.FacePanel;
import net.donila.friend.face.Peeper;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

public final class Peepers {
    public static final EntityType<Peeper> PEEPER = (EntityType)Registry.register((Registry)BuiltInRegistries.ENTITY_TYPE, (Identifier)McFriend.id("lupoglazych"), EntityType.Builder.of(Peeper::new, (MobCategory)MobCategory.CREATURE).sized(0.6f, 1.8f).build(net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey)net.minecraft.core.registries.Registries.ENTITY_TYPE, (Identifier)McFriend.id("lupoglazych"))));
    public static final Item GAZE = (Item)Registry.register((Registry)BuiltInRegistries.ITEM, (Identifier)McFriend.id("gaze"), (new EyeWand(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, McFriend.id("gaze"))).stacksTo(1))));
    private static final ResourceKey<CreativeModeTab> TOOLS = ResourceKey.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (Identifier)Identifier.withDefaultNamespace((String)"tools_and_utilities"));

    private Peepers() {
    }

    public static void register() {
        Атрибуты.зарегистрировать(PEEPER, () -> (AttributeSupplier.Builder)Peeper.createAttributes());
        CreativeModeTabEvents.modifyOutputEvent(TOOLS).register(output -> output.accept((ItemLike)GAZE));
        FacePanel.start();
    }
}
