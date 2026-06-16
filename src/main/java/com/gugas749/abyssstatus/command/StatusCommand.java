package com.gugas749.abyssstatus.command;

import com.gugas749.abyssstatus.data.RpStatus;
import com.gugas749.abyssstatus.data.StatusManager;
import com.gugas749.abyssstatus.network.StatusNetwork;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public class StatusCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("status")

                .then(Commands.literal("onrp")
                    .executes(ctx -> setOwnStatus(ctx, RpStatus.ON_RP)))

                .then(Commands.literal("offrp")
                    .executes(ctx -> setOwnStatus(ctx, RpStatus.OFF_RP)))

                .then(Commands.literal("afk")
                    .executes(ctx -> setOwnStatus(ctx, RpStatus.AFK)))

                .then(Commands.argument("target", EntityArgument.players())
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("onrp")
                        .executes(ctx -> setTargetStatus(ctx, RpStatus.ON_RP)))
                    .then(Commands.literal("offrp")
                        .executes(ctx -> setTargetStatus(ctx, RpStatus.OFF_RP)))
                    .then(Commands.literal("afk")
                        .executes(ctx -> setTargetStatus(ctx, RpStatus.AFK))))

                .executes(StatusCommand::showOwnStatus)
        );
    }

    private static int setOwnStatus(CommandContext<CommandSourceStack> ctx, RpStatus status) {
        CommandSourceStack src = ctx.getSource();
        if (!(src.getEntity() instanceof ServerPlayer player)) {
            src.sendFailure(Component.literal("Only players can use this command."));
            return 0;
        }

        StatusManager.setStatus(player.getUUID(), status);
        StatusNetwork.refreshAllTabListNames(player.getServer());

        src.sendSuccess(() -> Component.literal("Your status has been set to ")
                .append(status.getTagComponent())
                .append(Component.literal(".")), false);
        return 1;
    }

    private static int setTargetStatus(CommandContext<CommandSourceStack> ctx, RpStatus status)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "target");

        for (ServerPlayer target : targets) {
            StatusManager.setStatus(target.getUUID(), status);
            target.sendSystemMessage(Component.literal("An admin has set your status to ")
                    .append(status.getTagComponent())
                    .append(Component.literal(".")));
        }

        StatusNetwork.refreshAllTabListNames(src.getServer());

        src.sendSuccess(() -> Component.literal("Updated status to ")
                .append(status.getTagComponent())
                .append(Component.literal(" for " + targets.size() + " player(s).")), true);
        return 1;
    }

    private static int showOwnStatus(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        if (!(src.getEntity() instanceof ServerPlayer player)) {
            src.sendFailure(Component.literal("Only players can use this command."));
            return 0;
        }

        RpStatus status = StatusManager.getStatus(player.getUUID());
        src.sendSuccess(() -> Component.literal("Current status: ")
                .append(status.getTagComponent()), false);
        return 1;
    }
}
