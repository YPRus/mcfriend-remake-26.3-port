/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Spots;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;

public final class BoryaCommand {
    private static final int ДАЛЬ_НЕ_БОЛЬШЕ = 64;
    private static final int ПО_ВЫСОТЕ = 12;
    private static final float РАЗБРОС_ГРАДУСОВ = 30.0f;
    private static final int РАЗБРОС_БЛОКОВ = 3;
    private static final int ЖРЕБИЕВ = 24;
    private static final double НЕ_ВПЛОТНУЮ = 1.5;
    private static final boolean ДЛЯ_РЕБЯТ = BoryaCommand.class.getResource("/mcfriend-dlya-rebyat.txt") != null;

    private BoryaCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"боря").requires(кто -> ДЛЯ_РЕБЯТ || кто.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))).then(Commands.literal((String)"очнись").executes(c -> BoryaCommand.очнись((CommandSourceStack)c.getSource())))).then(((LiteralArgumentBuilder)Commands.literal((String)"моб").requires(кто -> кто.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))).then(((RequiredArgumentBuilder)BoryaCommand.места(Commands.argument((String)"кто", (ArgumentType)ResourceArgument.resource((CommandBuildContext)registry, (ResourceKey)Registries.ENTITY_TYPE)).suggests(SuggestionProviders.SUMMONABLE_ENTITIES), false).then(BoryaCommand.слово("дома", false, Где.ДОМА))).then((ArgumentBuilder)BoryaCommand.места(Commands.argument((String)"блоков", (ArgumentType)IntegerArgumentType.integer((int)1, (int)64)), true))))));
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T места(T узел, boolean сЧислом) {
        return (T)узел.executes(c -> BoryaCommand.моб((CommandContext<CommandSourceStack>)c, сЧислом, Где.ПЕРЕД, false)).then(Commands.literal((String)"шлем").executes(c -> BoryaCommand.моб((CommandContext<CommandSourceStack>)c, сЧислом, Где.ПЕРЕД, true))).then(BoryaCommand.слово("сзади", сЧислом, Где.СЗАДИ)).then(Commands.literal((String)"от").then(BoryaCommand.слово("тебя", сЧислом, Где.ОТ_ТЕБЯ))).then(Commands.literal((String)"за").then(BoryaCommand.слово("тобой", сЧислом, Где.ЗА_ТОБОЙ))).then(Commands.literal((String)"у").then(BoryaCommand.слово("тебя", сЧислом, Где.У_ТЕБЯ)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> слово(String слово, boolean сЧислом, Где где) {
        return (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)слово).executes(c -> BoryaCommand.моб((CommandContext<CommandSourceStack>)c, сЧислом, где, false))).then(Commands.literal((String)"шлем").executes(c -> BoryaCommand.моб((CommandContext<CommandSourceStack>)c, сЧислом, где, true)));
    }

    private static int очнись(CommandSourceStack откуда) {
        int сколько = 0;
        for (ServerLevel мир : откуда.getServer().getAllLevels()) {
            for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, BoryaEntity::погиб)) {
                боря.очнуться();
                ++сколько;
            }
        }
        int всего = сколько;
        откуда.sendSuccess(() -> Component.literal((String)(всего == 0 ? "Боря и так в сознании" : "Боря очнулся")), false);
        return всего;
    }

    private static int моб(CommandContext<CommandSourceStack> c, boolean сЧислом, Где где, boolean шлем) throws CommandSyntaxException {
        boolean вШлеме;
        BlockPos ноги;
        CommandSourceStack откуда = (CommandSourceStack)c.getSource();
        Holder.Reference кто = ResourceArgument.getSummonableEntityType(c, (String)"кто");
        int блоков = сЧислом ? IntegerArgumentType.getInteger(c, (String)"блоков") : где.даль;
        ServerLevel мир = откуда.getLevel();
        Vec3 я = откуда.getPosition();
        BoryaEntity боря = null;
        for (BoryaEntity любой : мир.getEntities(ModEntities.BORYA, всякий -> true)) {
            if (боря != null && !(любой.distanceToSqr(я) < боря.distanceToSqr(я))) continue;
            боря = любой;
        }
        if (боря == null) {
            откуда.sendFailure((Component)Component.literal((String)"Бори в этом мире нет"));
            return 0;
        }
        if (где == Где.ДОМА && боря.дом().дом() == null) {
            откуда.sendFailure((Component)Component.literal((String)"У Бори нет дома"));
            return 0;
        }
        double рост = ((EntityType)кто.value()).getDimensions().height();
        RandomSource жребий = мир.getRandom();
        BlockPos blockPos = ноги = где == Где.ДОМА ? BoryaCommand.вДоме(мир, боря, рост, жребий) : BoryaCommand.снаружи(откуда, боря, где, блоков, рост, жребий);
        if (ноги == null) {
            откуда.sendFailure((Component)Component.literal((String)(где == Где.ДОМА ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе")));
            return 0;
        }
        Entity моб = SummonCommand.createEntity((CommandSourceStack)откуда, (Holder.Reference)кто, (Vec3)Vec3.atBottomCenterOf((Vec3i)ноги), (CompoundTag)new CompoundTag(), (boolean)true);
        boolean bl = вШлеме = шлем && моб instanceof Mob;
        if (вШлеме) {
            ItemStack каска = new ItemStack((ItemLike)Items.LEATHER_HELMET);
            каска.set(DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE);
            каска.set(DataComponents.TOOLTIP_DISPLAY, каска.getOrDefault(DataComponents.TOOLTIP_DISPLAY, net.minecraft.world.item.component.TooltipDisplay.DEFAULT).withHidden(DataComponents.UNBREAKABLE, true));
            ((Mob)моб).setItemSlot(EquipmentSlot.HEAD, каска);
            ((Mob)моб).setDropChance(EquipmentSlot.HEAD, 0.0f);
        }
        Vec3 от = где.отТебя() ? я : боря.position();
        long вышло = Math.round(Math.hypot(моб.getX() - от.x, моб.getZ() - от.z));
        String сказать = (String)(где == Где.ДОМА ? ", " : ", " + вышло + " бл. ") + где.словами + (вШлеме ? ", в шлеме" : "");
        откуда.sendSuccess(() -> Component.literal((String)"Поставил: ").append(моб.getDisplayName()).append(сказать), false);
        return 1;
    }

    private static BlockPos снаружи(CommandSourceStack откуда, BoryaEntity боря, Где где, int блоков, double рост, RandomSource жребий) {
        ServerLevel мир = откуда.getLevel();
        Vec3 я = откуда.getPosition();
        Vec3 середина = где.отТебя() ? я : боря.position();
        float курс = switch (где.ordinal()) {
            case 1 -> боря.yBodyRot + 180.0f;
            case 2 -> {
                if (Math.hypot(боря.getX() - я.x, боря.getZ() - я.z) < 0.5) {
                    yield боря.yBodyRot;
                }
                yield (float)Math.toDegrees(Math.atan2(-(боря.getX() - я.x), боря.getZ() - я.z));
            }
            case 3 -> откуда.getRotation().y + 180.0f;
            case 4 -> жребий.nextFloat() * 360.0f;
            default -> боря.yBodyRot;
        };
        int разброс = Math.min(3, блоков / 3);
        for (int раз = 0; раз < 24; ++раз) {
            int даль;
            float угол = где == Где.У_ТЕБЯ ? жребий.nextFloat() * 360.0f : курс + (жребий.nextFloat() * 2.0f - 1.0f) * 30.0f;
            BlockPos ноги = BoryaCommand.встать(мир, середина, угол, даль = Math.max(1, блоков + жребий.nextInt(2 * разброс + 1) - разброс), рост);
            if (ноги == null || !BoryaCommand.неВплотную(ноги, боря, я)) continue;
            return ноги;
        }
        for (int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); --даль) {
            BlockPos ноги = BoryaCommand.встать(мир, середина, курс, даль, рост);
            if (ноги == null || !BoryaCommand.неВплотную(ноги, боря, я)) continue;
            return ноги;
        }
        return null;
    }

    private static BlockPos встать(ServerLevel мир, Vec3 середина, float курс, int даль, double рост) {
        float угол = курс * ((float)Math.PI / 180);
        return Spots.ground((BlockGetter)мир, Mth.floor((double)(середина.x - (double)(Mth.sin((float)угол) * (float)даль))), Mth.floor((double)(середина.z + (double)(Mth.cos((float)угол) * (float)даль))), Mth.floor((double)середина.y), 12, 12, рост);
    }

    private static boolean неВплотную(BlockPos ноги, BoryaEntity боря, Vec3 я) {
        Vec3 тут = Vec3.atBottomCenterOf((Vec3i)ноги);
        return Math.hypot(тут.x - боря.getX(), тут.z - боря.getZ()) >= 1.5 && Math.hypot(тут.x - я.x, тут.z - я.z) >= 1.5;
    }

    private static BlockPos вДоме(ServerLevel мир, BoryaEntity боря, double рост, RandomSource жребий) {
        ArrayList<BlockPos> места = new ArrayList<BlockPos>(Burrow.местаДома(боря, мир, Double.MAX_VALUE));
        места.removeIf(p -> Math.hypot((double)p.getX() + 0.5 - боря.getX(), (double)p.getZ() + 0.5 - боря.getZ()) < 1.5 || Spots.ground((BlockGetter)мир, p.getX(), p.getZ(), p.getY(), 0, 0, рост) == null);
        return места.isEmpty() ? null : (BlockPos)места.get(жребий.nextInt(места.size()));
    }

    private static enum Где {
        ПЕРЕД("перед Борей", 20),
        СЗАДИ("за спиной у Бори", 20),
        ОТ_ТЕБЯ("за Борей, с дальней от тебя стороны", 10),
        ЗА_ТОБОЙ("у тебя за спиной", 10),
        У_ТЕБЯ("рядом с тобой", 3),
        ДОМА("в доме Бори", 0);

        final String словами;
        final int даль;

        private Где(String словами, int даль) {
            this.словами = словами;
            this.даль = даль;
        }

        boolean отТебя() {
            return this == ЗА_ТОБОЙ || this == У_ТЕБЯ;
        }
    }
}

