/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Comparator;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public final class VillagerInBed {
    private static final double БОРЯ_БЛИЖЕ = 64.0;
    private static final double ПРИЦЕЛ = 6.0;

    private VillagerInBed() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"житель").requires(кто -> кто.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))).executes(c -> VillagerInBed.положить((CommandSourceStack)c.getSource()))));
    }

    private static int положить(CommandSourceStack откуда) throws CommandSyntaxException {
        BlockState s;
        boolean смотришь;
        ServerPlayer ты = откуда.getPlayerOrException();
        ServerLevel мир = ты.level();
        BlockPos кровать = VillagerInBed.подПрицелом(мир, ты);
        boolean bl = смотришь = кровать != null;
        if (кровать == null) {
            BoryaEntity боря = мир.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate(64.0), LivingEntity::isAlive).stream().min(Comparator.comparingDouble(arg_0 -> ((ServerPlayer)ты).distanceToSqr(arg_0))).orElse(null);
            if (боря == null) {
                откуда.sendFailure((Component)Component.literal((String)"Бори рядом нет (или посмотри на кровать)"));
                return 0;
            }
            кровать = боря.кровать().где();
            if (кровать == null) {
                откуда.sendFailure((Component)Component.literal((String)"У Бори нет своей кровати — назначь колесом «Это твоя кровать» или посмотри на кровать"));
                return 0;
            }
        }
        if (!((s = мир.getBlockState(кровать)).getBlock() instanceof BedBlock) || ((Boolean)s.getValue((Property)BedBlock.OCCUPIED)).booleanValue()) {
            откуда.sendFailure((Component)Component.literal((String)(смотришь ? "Эта кровать занята" : "Кровать Бори занята или её нет")));
            return 0;
        }
        Villager житель = (Villager)net.minecraft.world.entity.EntityTypes.VILLAGER.create((Level)мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST);
        if (житель == null) {
            return 0;
        }
        житель.snapTo((double)кровать.getX() + 0.5, (double)кровать.getY(), (double)кровать.getZ() + 0.5, 0.0f, 0.0f);
        мир.addFreshEntity((Entity)житель);
        BlockPos место = кровать;
        мир.getPoiManager().take(тип -> тип.is(PoiTypes.HOME), (тип, где) -> где.equals(место), место, 1);
        житель.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of((ResourceKey)мир.dimension(), (BlockPos)кровать));
        житель.startSleeping(кровать);
        McFriend.LOGGER.info("Боря: /житель — житель лёг в {} {}", (смотришь ? "кровать под прицелом" : "кровать Бори"), кровать.toShortString());
        откуда.sendSuccess(() -> Component.literal((String)(смотришь ? "Житель лёг в эту кровать." : "Житель лёг в кровать Бори. Ночью Боря придёт и прогонит его.")), false);
        return 1;
    }

    private static BlockPos подПрицелом(ServerLevel мир, ServerPlayer ты) {
        BlockHitResult попал;
        HitResult hitResult = ты.pick(6.0, 1.0f, false);
        if (!(hitResult instanceof BlockHitResult) || (попал = (BlockHitResult)hitResult).getType() != HitResult.Type.BLOCK) {
            return null;
        }
        BlockPos где = попал.getBlockPos();
        BlockState s = мир.getBlockState(где);
        if (!(s.getBlock() instanceof BedBlock)) {
            return null;
        }
        return s.getValue((Property)BedBlock.PART) == BedPart.HEAD ? где : где.relative((Direction)s.getValue((Property)BedBlock.FACING));
    }
}

