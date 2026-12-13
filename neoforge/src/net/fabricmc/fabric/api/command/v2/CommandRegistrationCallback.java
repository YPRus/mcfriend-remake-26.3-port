package net.fabricmc.fabric.api.command.v2;

import com.mojang.brigadier.CommandDispatcher;
import net.donila.friend.neoforge.Bridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import java.util.List;

@FunctionalInterface
public interface CommandRegistrationCallback {
    @SuppressWarnings({"unchecked", "rawtypes"})
    Event<CommandRegistrationCallback> EVENT = Event.of((List) Bridge.COMMANDS);

    void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, Commands.CommandSelection environment);
}
