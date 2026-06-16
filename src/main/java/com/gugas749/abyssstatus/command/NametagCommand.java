package com.gugas749.abyssstatus.command;

import com.gugas749.abyssstatus.data.StatusManager;
import com.gugas749.abyssstatus.network.StatusNetwork;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class NametagCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("nametag")
                .requires(src -> src.hasPermission(2))
                .executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    if (!(src.getEntity() instanceof ServerPlayer player)) {
                        src.sendFailure(Component.literal("Only players can use this command."));
                        return 0;
                    }

                    StatusManager.toggleOpNametagVisible(player.getUUID());
                    boolean now = StatusManager.getOpNametagVisible(player.getUUID());

                    // Sync new state to this player's client
                    StatusNetwork.syncToPlayer(player);

                    src.sendSuccess(() -> Component.literal("Nametags for you: ")
                            .append(Component.literal(now ? "ON" : "OFF")
                                    .withStyle(now ? ChatFormatting.GREEN : ChatFormatting.RED)), false);
                    return 1;
                })
        );
    }
}
