package com.gugas749.abyssstatus.command;

import com.gugas749.abyssstatus.data.RpStatus;
import com.gugas749.abyssstatus.data.StatusManager;
import com.gugas749.abyssstatus.event.PlayerEventHandler;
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
            Commands.literal("abyssstatus")

                // /status onrp
                .then(Commands.literal("onrp")
                    .executes(ctx -> setOwnStatus(ctx, RpStatus.ON_RP)))

                // /status offrp
                .then(Commands.literal("offrp")
                    .executes(ctx -> setOwnStatus(ctx, RpStatus.OFF_RP)))

                // /status afk
                .then(Commands.literal("afk")
                    .executes(ctx -> setOwnStatus(ctx, RpStatus.AFK)))

                // /status visibility
                .then(Commands.literal("visibility")
                    .executes(ctx -> toggleOwnVisibility(ctx))

                    // /status visibility server on|off
                    .then(Commands.literal("server")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("on")
                            .executes(ctx -> setServerVisibility(ctx, true)))
                        .then(Commands.literal("off")
                            .executes(ctx -> setServerVisibility(ctx, false)))))

                // /status <player> onrp|offrp|afk
                .then(Commands.argument("target", EntityArgument.players())
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("onrp")
                        .executes(ctx -> setTargetStatus(ctx, RpStatus.ON_RP)))
                    .then(Commands.literal("offrp")
                        .executes(ctx -> setTargetStatus(ctx, RpStatus.OFF_RP)))
                    .then(Commands.literal("afk")
                        .executes(ctx -> setTargetStatus(ctx, RpStatus.AFK))))

                // /status (no args) - show own status
                .executes(ctx -> showOwnStatus(ctx))
        );
    }

    // -------------------------
    // Own status
    // -------------------------

    private static int setOwnStatus(CommandContext<CommandSourceStack> ctx, RpStatus status) {
        CommandSourceStack src = ctx.getSource();
        if (!(src.getEntity() instanceof ServerPlayer player)) {
            src.sendFailure(Component.literal("[AbyssStatus] Only players can use this command."));
            return 0;
        }

        StatusManager.setStatus(player.getUUID(), status);
        PlayerEventHandler.updateNameTag(player);

        src.sendSuccess(() -> Component.literal("[AbyssStatus] Your status has been set to ")
                .append(status.getTagComponent())
                .append(Component.literal(".")), false);
        return 1;
    }

    private static int showOwnStatus(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        if (!(src.getEntity() instanceof ServerPlayer player)) {
            src.sendFailure(Component.literal("[AbyssStatus] Only players can use this command."));
            return 0;
        }

        RpStatus status = StatusManager.getStatus(player.getUUID());
        boolean visServer = StatusManager.isServerVisibilityEnabled();
        boolean visPlayer = StatusManager.getPlayerVisibility(player.getUUID());

        src.sendSuccess(() -> Component.literal("[AbyssStatus] Current status: ")
                .append(status.getTagComponent())
                .append(Component.literal(" | Tags visible: " + (visServer && visPlayer ? "Yes" : "No"))
                        .withStyle(ChatFormatting.GRAY)), false);
        return 1;
    }

    // -------------------------
    // Target status (OP only)
    // -------------------------

    private static int setTargetStatus(CommandContext<CommandSourceStack> ctx, RpStatus status) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "target");

        for (ServerPlayer target : targets) {
            StatusManager.setStatus(target.getUUID(), status);
            PlayerEventHandler.updateNameTag(target);
        }

        src.sendSuccess(() -> Component.literal("[AbyssStatus] Updated status to ")
                .append(status.getTagComponent())
                .append(Component.literal(" for " + targets.size() + " player(s).")), true);
        return 1;
    }

    // -------------------------
    // Visibility
    // -------------------------

    private static int toggleOwnVisibility(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        if (!(src.getEntity() instanceof ServerPlayer player)) {
            src.sendFailure(Component.literal("[AbyssStatus] Only players can use this command."));
            return 0;
        }

        StatusManager.togglePlayerVisibility(player.getUUID());
        boolean nowVisible = StatusManager.getPlayerVisibility(player.getUUID());

        // Refresh nametags for this player's view
        PlayerEventHandler.refreshAllNameTagsForPlayer(player);

        src.sendSuccess(() -> Component.literal("[AbyssStatus] Status visibility for you is now: ")
                .append(Component.literal(nowVisible ? "ON" : "OFF")
                        .withStyle(nowVisible ? ChatFormatting.GREEN : ChatFormatting.RED)), false);
        return 1;
    }

    private static int setServerVisibility(CommandContext<CommandSourceStack> ctx, boolean enabled) {
        StatusManager.setServerVisibility(enabled);

        // Refresh all players' nametags
        ctx.getSource().getServer().getPlayerList().getPlayers()
                .forEach(PlayerEventHandler::updateNameTag);

        ctx.getSource().sendSuccess(() -> Component.literal("[AbyssStatus] Server-wide status visibility set to: ")
                .append(Component.literal(enabled ? "ON" : "OFF")
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED)), true);
        return 1;
    }
}
