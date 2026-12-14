package com.dodgeman.shw.networking;

import com.dodgeman.shw.client.commands.HomeCommand;
import com.dodgeman.shw.networking.packet.GoHomeC2SPacket;
import dev.architectury.networking.NetworkManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Cross-loader networking, backed by the Architectury {@link NetworkManager}.
 * Registration runs on both sides from the common init: the client side makes the payload
 * sendable, the server side installs the handler.
 */
public class ModMessage {

    public static void register() {
        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                GoHomeC2SPacket.TYPE,
                GoHomeC2SPacket.STREAM_CODEC,
                ModMessage::handleGoHome);
    }

    private static void handleGoHome(GoHomeC2SPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> {
            ServerPlayer player = (ServerPlayer) context.getPlayer();
            MinecraftServer server = player.level().getServer();
            if (server == null) return;

            // MC 26.4 removed Commands#getDispatcher; performPrefixedCommand reports errors to the player itself.
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), HomeCommand.COMMAND_NAME);
        });
    }

    public static void sendGoHome() {
        NetworkManager.sendToServer(new GoHomeC2SPacket());
    }
}
