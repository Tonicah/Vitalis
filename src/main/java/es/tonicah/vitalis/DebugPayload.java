package es.tonicah.vitalis;

import java.util.WeakHashMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

record DebugPayload(String text) implements CustomPacketPayload {
    static final Type<DebugPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("vitalis", "debug"));
    private static final WeakHashMap<Player, DebugPayload> RECEIVED = new WeakHashMap<>();

    @Override public Type<DebugPayload> type() {
        return TYPE;
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(TYPE, StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, DebugPayload::text, DebugPayload::new), (packet, context) -> {
            var player = context.player();
            if (packet.text.isEmpty()) {
                RECEIVED.remove(player);
                return;
            }
            RECEIVED.put(player, packet);
        });
    }

    static DebugPayload received(Player player) {
        return RECEIVED.get(player);
    }

    static void send(ServerPlayer player, String text) {
        PacketDistributor.sendToPlayer(player, new DebugPayload(text));
    }
}
