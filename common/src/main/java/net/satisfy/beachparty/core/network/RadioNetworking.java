package net.satisfy.beachparty.core.network;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.satisfy.beachparty.client.RadioSoundManager;
import net.satisfy.beachparty.core.util.BeachpartyIdentifier;

public class RadioNetworking {
    public static final ResourceLocation RADIO_STATE_PACKET = new BeachpartyIdentifier("radio_state");

    public static void initClient() {
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, RADIO_STATE_PACKET, (buf, context) -> {
            BlockPos pos = buf.readBlockPos();
            boolean playing = buf.readBoolean();
            int trackIndex = buf.readInt();

            context.queue(() -> {
                if (playing) {
                    RadioSoundManager.play(pos, trackIndex);
                } else {
                    RadioSoundManager.stop(pos);
                }
            });
        });
    }

    public static void sendToTracking(ServerLevel level, BlockPos pos, boolean playing, int trackIndex) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(pos);
        buf.writeBoolean(playing);
        buf.writeInt(trackIndex);

        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(pos, 64.0)) {
                FriendlyByteBuf copy = new FriendlyByteBuf(buf.retainedDuplicate());
                NetworkManager.sendToPlayer(player, RADIO_STATE_PACKET, copy);
            }
        }
        buf.release();
    }
}
