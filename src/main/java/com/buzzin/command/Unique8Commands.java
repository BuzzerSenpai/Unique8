package com.buzzin.command;

import com.buzzin.config.Unique8Config;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.literal;

public class Unique8Commands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            registerUnique8Command(dispatcher);
        });
    }

    private static void registerUnique8Command(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                literal("unique8")
                        .requires(source -> source.hasPermission(2))
                        .then(literal("reload")
                                .executes(context -> {
                                    Unique8Config.load();

                                    context.getSource().sendSuccess(
                                            () -> Component.literal("Reloaded Unique 8 config."),
                                            false
                                    );

                                    return 1;
                                })
                        )
        );
    }
}