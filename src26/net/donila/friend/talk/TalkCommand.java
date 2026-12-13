/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Talk;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

public final class TalkCommand {
    private static final double NEAR = 32.0;

    private TalkCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            LiteralArgumentBuilder<CommandSourceStack> ответ = Commands.literal("answer")
                // Без аргументов — промолчать в текущем разговоре.
                .executes(c -> TalkCommand.новейший(c, -1));

            // Один аргумент — номер ответа в текущем разговоре.
            RequiredArgumentBuilder<CommandSourceStack, Integer> индекс =
                Commands.argument("index", (ArgumentType)IntegerArgumentType.integer(-1));
            индекс.executes(c -> TalkCommand.новейший(c, IntegerArgumentType.getInteger(c, "index")));
            ответ.then(индекс);

            // Старая форма с внутренним номером строки — для старых кнопок в чате.
            RequiredArgumentBuilder<CommandSourceStack, Long> строка =
                Commands.argument("line", (ArgumentType)LongArgumentType.longArg(1L));
            RequiredArgumentBuilder<CommandSourceStack, Integer> старыйИндекс =
                Commands.argument("index", (ArgumentType)IntegerArgumentType.integer(-1));
            старыйИндекс.executes(TalkCommand::answer);
            строка.then(старыйИндекс);
            ответ.then(строка);

            LiteralArgumentBuilder<CommandSourceStack> корень = Commands.literal("mcfriend");
            корень.then(ответ);
            корень.then(Commands.literal("talk").executes(TalkCommand::test));
            dispatcher.register(корень);
        });
    }

    private static int новейший(CommandContext<CommandSourceStack> context, int index) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Talk.Reply reply = Talk.answerNewest(index, player);
        player.sendSystemMessage(Component.literal(reply.taken() ? "→ " + reply.Component() : "(" + reply.Component() + ")").withStyle(ChatFormatting.GRAY));
        return reply.taken() ? 1 : 0;
    }

    private static int answer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
        Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, (String)"line"), IntegerArgumentType.getInteger(context, (String)"index"), player);
        player.sendSystemMessage((Component)Component.literal((String)(reply.taken() ? "→ " + reply.Component() : "(" + reply.Component() + ")")).withStyle(ChatFormatting.GRAY));
        return reply.taken() ? 1 : 0;
    }

    private static int test(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
        BoryaEntity who = null;
        double best = 1024.0;
        for (BoryaEntity one : player.level().getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(32.0), entity -> !entity.isSpectator())) {
            double distance = one.distanceToSqr((Entity)player);
            if (!(distance < best)) continue;
            best = distance;
            who = one;
        }
        if (who == null) {
            player.sendSystemMessage((Component)Component.literal((String)"(Бори рядом нет)").withStyle(ChatFormatting.GRAY));
            return 0;
        }
        BoryaEntity speaker = who;
        Talk.Line line = Talk.begin(speaker, player, "проверка", "Проверка разговора. Выбери ответ или промолчи.", List.of("да", "нет", "не знаю"), true, 20, speaker.switched("говорить через ЛЛМ"), null);
        line.then = answer -> player.sendSystemMessage((Component)Component.literal((String)("<" + speaker.getName().getString() + "> понял: «" + answer + "»")));
        return 1;
    }
}

