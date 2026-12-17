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

record VisionPayload(int bits) implements CustomPacketPayload {
    static final Type<VisionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("vitalis", "vision"));
    private static final WeakHashMap<ServerPlayer, Integer> SENT = new WeakHashMap<>();
    private static final WeakHashMap<Player, VisionProfile> RECEIVED = new WeakHashMap<>();

    @Override public Type<VisionPayload> type() {
        return TYPE;
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, StreamCodec.composite(
                ByteBufCodecs.VAR_INT, VisionPayload::bits, VisionPayload::new), (packet, context) -> {
            if (packet.bits == 0) RECEIVED.remove(context.player());
            else RECEIVED.put(context.player(), VisionProfile.unpack(packet.bits));
        });
    }

    static void sync(ServerPlayer player, VisionProfile profile) {
        int bits = profile.packed();
        int previous = SENT.getOrDefault(player, 0);
        if (previous == bits) return;
        if (bits == 0) SENT.remove(player);
        else SENT.put(player, bits);
        PacketDistributor.sendToPlayer(player, new VisionPayload(bits));
    }

    static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SENT.remove(player);
    }

    static VisionProfile received(Player player) {
        return RECEIVED.getOrDefault(player, VisionProfile.CLEAR);
    }
}
