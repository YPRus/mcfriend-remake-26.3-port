/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public class ModEntities {
    public static final EntityType<FriendEntity> FRIEND = (EntityType)Registry.register((Registry)BuiltInRegistries.ENTITY_TYPE, (Identifier)McFriend.id("friend"), EntityType.Builder.of(FriendEntity::new, (MobCategory)MobCategory.CREATURE).sized(0.6f, 1.8f).build(net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey)net.minecraft.core.registries.Registries.ENTITY_TYPE, (Identifier)McFriend.id("friend"))));
    public static final EntityType<WalkerEntity> WALKER = (EntityType)Registry.register((Registry)BuiltInRegistries.ENTITY_TYPE, (Identifier)McFriend.id("walker"), EntityType.Builder.of(WalkerEntity::new, (MobCategory)MobCategory.CREATURE).sized(0.6f, 1.8f).build(net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey)net.minecraft.core.registries.Registries.ENTITY_TYPE, (Identifier)McFriend.id("walker"))));
    public static final EntityType<BoryaEntity> BORYA = (EntityType)Registry.register((Registry)BuiltInRegistries.ENTITY_TYPE, (Identifier)McFriend.id("borya"), EntityType.Builder.of(BoryaEntity::new, (MobCategory)MobCategory.CREATURE).sized(0.6f, 1.8f).clientTrackingRange(10).build(net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey)net.minecraft.core.registries.Registries.ENTITY_TYPE, (Identifier)McFriend.id("borya"))));

    public static void register() {
        Атрибуты.зарегистрировать(FRIEND, () -> (AttributeSupplier.Builder)FriendEntity.createAttributes());
        Атрибуты.зарегистрировать(WALKER, () -> (AttributeSupplier.Builder)WalkerEntity.createAttributes());
        Атрибуты.зарегистрировать(BORYA, () -> (AttributeSupplier.Builder)WalkerEntity.createAttributes());
    }
}

